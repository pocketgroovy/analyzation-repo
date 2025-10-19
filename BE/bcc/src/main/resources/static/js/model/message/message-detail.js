(function () {
  "use strict";

  var app = angular.module("BijinApp");
  app.controller("MessageDetailController", [
    "$scope",
    "$rootScope",
    "$routeParams",
    "$filter",
    "$location",
    "$anchorScroll",
    "$timeout",
    "$localStorage",
    "$modal",
    "messageListResource",
    "offerMessageListResource",
    "castAcknowledgmentResource",
    "errorHandler",
    "bootstrapModal",
    "$window",
    "messageReplaceValue",
    "fileChecker",
    "offerStatusForCast",
    "subscriberStatusForCast",
    "messageUrlService",
    "checkCancelJobResource",
    function (
      $scope,
      $rootScope,
      $routeParams,
      $filter,
      $location,
      $anchorScroll,
      $timeout,
      $localStorage,
      $modal,
      messageListResource,
      offerMessageListResource,
      castAcknowledgmentResource,
      errorHandler,
      bootstrapModal,
      $window,
      messageReplaceValue,
      fileChecker,
      offerStatusForCast,
      subscriberStatusForCast,
      messageUrlService,
      checkCancelJobResource
    ) {
      var ctrl = this;
      ctrl.messageReplaceValue = messageReplaceValue;
      ctrl.disibleTag = false;
      $scope.$storage = $localStorage;
      ctrl.isMobile = isMobileBrowser();
      ctrl.dateNow = new Date();
      ctrl.disableSendMessage = false;
      ctrl.init = function (messageExchange) {
        ctrl.messageExchange = messageExchange;
        if (ctrl.messageExchange.imagePath) {
          ctrl.messageExchange.imagePath =
            ctrl.messageExchange.imagePath.split("bmsImageHash1")[0] +
            "smallImage/bmsImageHash1" +
            ctrl.messageExchange.imagePath.split("bmsImageHash1")[1];
        }
        ctrl.checkCancelJob(messageExchange.job.id, messageExchange.subscriberId);
      };
      ctrl.messageTemplate = {
        1: "［定型文］はい。承知いたしました。",
        2: "［定型文］いいえ。今回は参加を控えさせてください。",
        3: "［定型文］内容確認いたしました。問題ございません、よろしくお願いいたします。",
        4: "［定型文］検討するため、稼働場所や出演条件について、詳細内容を教えていただけますでしょうか？",
        5: "［定型文］参加させていただきたいのですが、日程の都合がつきません。日程調整することは可能でしょうか？",
        6: "［定型文］定型文での回答しか出来ないためお答えすることができません。（事務局から：フリーメッセージを行うには【合格確定・決済】をお願いします。）",
      };

      // 画像取り消し
      ctrl.removeImage = function () {
        ctrl.model.img = null;
      };

       ctrl.checkCancelJob = function (jobId, modelId) {
         checkCancelJobResource.getPage({ jobId }, function (data) {
             ctrl.disableSendMessage = data.jobCancel;
           }, function (err) {
             ctrl.disableSendMessage = false;
           }
         )
       };
      // メッセージ取得
      ctrl.getMessages = function () {
        ctrl.modelImagePath = ctrl.messageExchange.imagePath;
        if (
          ctrl.messageExchange.job.jobType === 0 ||
          (ctrl.messageExchange.subscriberStatus !== 7 &&
            ctrl.messageExchange.subscriberStatus !== 8)
        ) {
          ctrl.disableWarning = true;
        } else {
          ctrl.disableWarning = ctrl.showNotificationMessage();
        }
        ctrl.messages;
        if (ctrl.messageExchange.job.jobType == 0) {
          // 募集
          messageListResource.query(
            {
              id: ctrl.messageExchange.subscriberId,
              jobType: ctrl.messageExchange.job.jobType,
            },
            function (data) {
              ctrl.messages = data;

              // PDFかチェック
              for (var i = 0; i < ctrl.messages.length; i++) {
                ctrl.messages[i].hasPdf = fileChecker.isPdf(
                  ctrl.messages[i].img
                );
                ctrl.messages[i].hasPicture = fileChecker.isPicture(
                  ctrl.messages[i].img
                );
              }
            }
          );
        } else {
          // 指名
          messageListResource.query(
            {
              id: ctrl.messageExchange.offerId,
              jobType: ctrl.messageExchange.job.jobType,
            },
            function (data) {
              ctrl.messages = data;

              // PDFかチェック
              for (var i = 0; i < ctrl.messages.length; i++) {
                ctrl.messages[i].hasPdf = fileChecker.isPdf(
                  ctrl.messages[i].img
                );
                ctrl.messages[i].hasPicture = fileChecker.isPicture(
                  ctrl.messages[i].img
                );
              }
            }
          );
        }
      };

      // キャストステータス表示
      ctrl.displayStatusText = function (dto) {
        var statusArea = document.getElementById("castStatus");
        var statusElem = angular.element(statusArea);
        var status;
        if (ctrl.jobType == 0) {
          status = dto.subscriberStatus;
          //募集で、合格かつ未決済の場合は、「クライアント検討中」
          if (dto.subscriberStatus == 2 && dto.settlementStatus == 0) {
            status = 3;
          } else if (dto.subscriberStatus == 2) {
            statusElem.addClass("green");
          } else if (dto.subscriberStatus == 4) {
            statusElem.addClass("gray");
          }
          return subscriberStatusForCast[status];
        } else {
          status = dto.subscriberStatus;
          if (status == 6 || status == 8 || status == 9 || status == 10) {
            statusElem.addClass("orange");
          } else if (status == 2 || status == 3 || status == 4) {
            statusElem.addClass("gray");
          }
          if (status === 6 && dto.recruitmentEndDatetime < ctrl.dateNow) {
            return "回答期限切れ";
          }
          return offerStatusForCast[status];
        }
      };
      //フリーワードでのメッセージ入力可否判定
      ctrl.isFreeMessageInput = function (messages) {
        if(ctrl.disableSendMessage) {
            return ctrl.disableSendMessage;
        }
        if (ctrl.jobType == 0) {
          // 募集の場合は、「2:合格」かつ「決済済み(0以外)」
          return (
              messages.subscriberStatus == 2 || messages.subscriberStatus == 3
          );
        } else {
          // 指名の場合は、「7:保留/検討中」または「8or9:承諾済/合格候補」または「10:合格」
          return (
            messages.subscriberStatus == 7 ||
            messages.subscriberStatus == 8 ||
            messages.subscriberStatus == 9 ||
            messages.subscriberStatus == 10
          );
        }
      };

      ctrl.isShowMessageOptions = function (messages) {
        if (ctrl.disableSendMessage) {
          return ctrl.disableSendMessage;
        }
        if (ctrl.jobType == 0) {
          return (
              messages.subscriberStatus == 2 || messages.subscriberStatus == 3
          );
        }
        return false;
      };

      ctrl.isMessageButton = function (messages) {
        if (ctrl.jobType == 0) {
          return messages.subscriberStatus != 4;
        } else {
          return (
            messages.subscriberStatus != 2 &&
            messages.subscriberStatus != 3 &&
            messages.subscriberStatus != 4
          );
        }
      };

      //Focusで発動
      ctrl.isFreeMessageFocus = function (messages) {
        if (!ctrl.isFreeMessageInput(ctrl.messageExchange)) {
          return true;
        } else {
          return false;
        }
      };

      ctrl.messageAddUser = function (message, userType) {
        if (userType == 3) {
          if (message != null)
            return "[所属プロダクションからのメッセージ] \n" + message;
          else return "[所属プロダクションからのメッセージ]";
        } else {
          return message;
        }
      };

      // メッセージ送信
      ctrl.send = function (allError) {
        //HBLAB 20210330 Handle content type error and max size error

        if (ctrl.model && ctrl.model.img != null) {
          if (allError.maxSize) {
            bootstrapModal
              .castUiAlert("画像サイズが上限を超えています", null, "閉じる")
              .result.then(function () {});
            return false;
          }

          if (allError.contentTypes) {
            bootstrapModal
              .castUiAlert(
                "指定された拡張子（PNG/JPG/JPEG/GIF）ではありません。",
                null,
                "閉じる"
              )
              .result.then(function () {});
            return false;
          }
        }

        //HBLAB 20210330 End

        //HBLAB 20210331 Add condition
        if (
          ctrl.model != null &&
          ctrl.model.img != null &&
          ctrl.model.img.type.toLowerCase() == "application/pdf"
        ) {
          bootstrapModal
            .messageAlert("PDFファイルは送信できません")
            .result.then(function () {
              $window.location.reload();
            });
          return false;
        }
        // replace url with link tag
        ctrl.message = messageUrlService.replaceURLs(ctrl.message);
        var nowDate = new Date();
        try {
          var messageDatamessageData = {
            subscriberId: ctrl.messageExchange.subscriberId,
            clientId: ctrl.messageExchange.clientId,
            senderId: ctrl.messageExchange.subscriberId,
            receiverId: ctrl.messageExchange.clientId,
            subscriberNickname: ctrl.messageExchange.subscriberNickname,
            clientName: ctrl.messageExchange.clientName,
            message: ctrl.message,
            img: ctrl.model.img,
            senderDatetime: nowDate,
            senderType: 2,
            jobId: ctrl.messageExchange.job.id,
            modelId: ctrl.auth.userId,
          };
        } catch (e) {
          var messageData = {
            subscriberId: ctrl.messageExchange.subscriberId,
            clientId: ctrl.messageExchange.clientId,
            senderId: ctrl.messageExchange.subscriberId,
            receiverId: ctrl.messageExchange.clientId,
            subscriberNickname: ctrl.messageExchange.subscriberNickname,
            clientName: ctrl.messageExchange.clientName,
            message: ctrl.message,
            senderDatetime: nowDate,
            senderType: 2,
            jobId: ctrl.messageExchange.job.id,
            modelId: ctrl.auth.userId,
          };
        }

        // 指名オファーの場合はOfferIdを設定
        if (ctrl.messageExchange.job.jobType == 1) {
          messageData.offerId = ctrl.messageExchange.offerId;
        }

        bootstrapModal
          .castUiConfirm(
            "メッセージを送信します。よろしいですか？",
            "メッセージ送信"
          )
          .result.then(function () {
            if (ctrl.messageExchange.job.jobType == 0) {
              messageListResource.edit(
                messageData,
                function (data) {
                  bootstrapModal
                    .castUiAlert(
                      "メッセージが送信されました。",
                      "メッセージの送信",
                      "閉じる"
                    )
                    .result.then(function () {
                      $window.location.reload();
                    });
                },
                function (err) {
                  errorHandler.castUiHandle(err);
                  console.log(err);
                }
              );
            } else {
              offerMessageListResource.edit(
                messageData,
                function (data) {
                  bootstrapModal
                    .castUiAlert(
                      "メッセージが送信されました。",
                      "メッセージの送信",
                      "閉じる"
                    )
                    .result.then(function () {
                      $window.location.reload();
                    });
                },
                function (err) {
                  errorHandler.castUiHandle(err);
                  console.log(err);
                }
              );
            }
          });
      };

      // 定型文反映
      ctrl.setResponse = function (response) {
        ctrl.message = response;
      };

      ctrl.cancelImg = function () {
        ctrl.model.img = null;
        angular.element(document.getElementById("messageimg_input")).val(null);
      };

      // 増額金額計算
      ctrl.calcFee = function (fee, ratio, increaseType) {
        if (100 == ratio || increaseType == 2) {
          return fee;
        } else {
          return Math.floor(fee * (ratio / 100));
        }
      };

      // 報酬増額の回答
      ctrl.updateCastAcknowledgmentFlag = function (messageId, status) {
        var text = "";
        if (status == 1) {
          text = "報酬増額を了承いたします。よろしいですか？";
        } else {
          text = "報酬増額を拒否いたします。よろしいですか？";
        }
        bootstrapModal
          .castUiConfirm(text, "増額申請への回答")
          .result.then(function () {
            castAcknowledgmentResource.update(
              { id: messageId, status: status },
              function (data) {
                bootstrapModal
                  .castUiAlert(
                    "増額申請に回答しました。",
                    "増額申請への回答",
                    "閉じる"
                  )
                  .result.then(function () {
                    $window.location.reload();
                  });
              },
              function (err) {
                errorHandler.castUiHandle(err);
                console.log(err);
              }
            );
          });
      };

      //各画面への遷移
      ctrl.changePage = function (path) {
        $window.location.pathname = path;
      };

      //案件詳細への遷移
      ctrl.changeJobDetailPage = function () {
        $window.location.pathname = ctrl.jobDetailLink;
      };

      $(function () {
        var inputHeaderHeight = $(".message-header-wrap").innerHeight();
        $(".area-all").css("padding-top", inputHeaderHeight);

        var inputSpHeight = parseInt($(".message-input.sp").outerHeight(), 10);
        $("#messageArea").css("margin-bottom", inputSpHeight);
      });

      // Scroll to final line of message
      ctrl.scrollLoopId;
      let messageAreaDiv = document.getElementById("messageArea");
      ctrl.incrementScroll = function () {
        if (messageAreaDiv) {
          messageAreaDiv.scrollTop = messageAreaDiv.scrollHeight;
        }
      };
      ctrl.scrollLoopId = setInterval(ctrl.incrementScroll, 100);

      messageAreaDiv.addEventListener("touchmove", function (e) {
        ctrl.destroyScroll();
      });

      window.addEventListener("load", function (e) {
        ctrl.destroyScroll();
      });

      // Clear interval of scroll activity
      ctrl.destroyScroll = function () {
        clearInterval(ctrl.scrollLoopId);
      };

      //メッセージテキストボックス高さ調整
      function resize(Tarea) {
        var areaH = Tarea.style.height;
        areaH = parseInt(areaH) - 42;
        if (areaH < 0) {
          areaH = 0;
        }
        Tarea.style.height = areaH + "px";
        Tarea.style.height = parseInt(Tarea.scrollHeight + 0) + "px";
      }
      onload = function () {
        var els = document.getElementsByClassName("message__textarea__height");
        for (var i = 0; i < els.length; i++) {
          var obj = els[i];
          resize(obj);
          obj.onkeyup = function () {
            resize(this);
          };
        }
      };

      ctrl.clickDisibleTag = function () {
        var disableWarnings = $scope.$storage.disableWarning;
        if (!disableWarnings) {
          disableWarnings = [];
        }
        var obj = {
          id:
            "disableWarning" +
            ctrl.messageExchange.job.jobToken +
            ctrl.messageExchange.offerId,
          value: ctrl.disibleTag,
        };
        var oldData = disableWarnings.filter(function (warnning) {
          if (
            warnning.id !==
            "disableWarning" +
              ctrl.messageExchange.jobToken +
              ctrl.messageExchange.offerId
          ) {
            return warnning;
          }
        });
        disableWarnings = oldData;
        disableWarnings.push(obj);
        $scope.$storage.disableWarning = disableWarnings;
      };

      ctrl.closeModal = function ($event) {
        if (!$event || $("#modalContent").has($event.target).length === 0) {
          ctrl.disableWarning = true;
        }
      };

      function isMobileBrowser() {
        var check = false;
        /* jshint ignore:start */
        (function (a) {
          if (
            /(android|bb\d+|meego).+mobile|avantgo|bada\/|blackberry|blazer|compal|elaine|fennec|hiptop|iemobile|ip(hone|od)|iris|kindle|lge |maemo|midp|mmp|mobile.+firefox|netfront|opera m(ob|in)i|palm( os)?|phone|p(ixi|re)\/|plucker|pocket|psp|series(4|6)0|symbian|treo|up\.(browser|link)|vodafone|wap|windows ce|xda|xiino|android|ipad|playbook|silk/i.test(
              a
            ) ||
            /1207|6310|6590|3gso|4thp|50[1-6]i|770s|802s|a wa|abac|ac(er|oo|s\-)|ai(ko|rn)|al(av|ca|co)|amoi|an(ex|ny|yw)|aptu|ar(ch|go)|as(te|us)|attw|au(di|\-m|r |s )|avan|be(ck|ll|nq)|bi(lb|rd)|bl(ac|az)|br(e|v)w|bumb|bw\-(n|u)|c55\/|capi|ccwa|cdm\-|cell|chtm|cldc|cmd\-|co(mp|nd)|craw|da(it|ll|ng)|dbte|dc\-s|devi|dica|dmob|do(c|p)o|ds(12|\-d)|el(49|ai)|em(l2|ul)|er(ic|k0)|esl8|ez([4-7]0|os|wa|ze)|fetc|fly(\-|_)|g1 u|g560|gene|gf\-5|g\-mo|go(\.w|od)|gr(ad|un)|haie|hcit|hd\-(m|p|t)|hei\-|hi(pt|ta)|hp( i|ip)|hs\-c|ht(c(\-| |_|a|g|p|s|t)|tp)|hu(aw|tc)|i\-(20|go|ma)|i230|iac( |\-|\/)|ibro|idea|ig01|ikom|im1k|inno|ipaq|iris|ja(t|v)a|jbro|jemu|jigs|kddi|keji|kgt( |\/)|klon|kpt |kwc\-|kyo(c|k)|le(no|xi)|lg( g|\/(k|l|u)|50|54|\-[a-w])|libw|lynx|m1\-w|m3ga|m50\/|ma(te|ui|xo)|mc(01|21|ca)|m\-cr|me(rc|ri)|mi(o8|oa|ts)|mmef|mo(01|02|bi|de|do|t(\-| |o|v)|zz)|mt(50|p1|v )|mwbp|mywa|n10[0-2]|n20[2-3]|n30(0|2)|n50(0|2|5)|n7(0(0|1)|10)|ne((c|m)\-|on|tf|wf|wg|wt)|nok(6|i)|nzph|o2im|op(ti|wv)|oran|owg1|p800|pan(a|d|t)|pdxg|pg(13|\-([1-8]|c))|phil|pire|pl(ay|uc)|pn\-2|po(ck|rt|se)|prox|psio|pt\-g|qa\-a|qc(07|12|21|32|60|\-[2-7]|i\-)|qtek|r380|r600|raks|rim9|ro(ve|zo)|s55\/|sa(ge|ma|mm|ms|ny|va)|sc(01|h\-|oo|p\-)|sdk\/|se(c(\-|0|1)|47|mc|nd|ri)|sgh\-|shar|sie(\-|m)|sk\-0|sl(45|id)|sm(al|ar|b3|it|t5)|so(ft|ny)|sp(01|h\-|v\-|v )|sy(01|mb)|t2(18|50)|t6(00|10|18)|ta(gt|lk)|tcl\-|tdg\-|tel(i|m)|tim\-|t\-mo|to(pl|sh)|ts(70|m\-|m3|m5)|tx\-9|up(\.b|g1|si)|utst|v400|v750|veri|vi(rg|te)|vk(40|5[0-3]|\-v)|vm40|voda|vulc|vx(52|53|60|61|70|80|81|83|85|98)|w3c(\-| )|webc|whit|wi(g |nc|nw)|wmlb|wonu|x700|yas\-|your|zeto|zte\-/i.test(
              a.substr(0, 4)
            )
          )
            check = true;
        })(navigator.userAgent || navigator.vendor || window.opera);
        /* jshint ignore:end */
        return check;
      }

      ctrl.showNotificationMessage = function () {
        var listWarnning = $scope.$storage.disableWarning;

        if (listWarnning && listWarnning != []) {
          var disableWarning = listWarnning.filter(function (warnning) {
            if (
              warnning.id ==
              "disableWarning" +
                ctrl.messageExchange.jobToken +
                ctrl.messageExchange.offerId
            ) {
              return warnning;
            }
          });

          return disableWarning[0] ? disableWarning[0].value : false;
        }
      };

      ctrl.dowloadFile = function (message) {
        window.location.href =
          window.location.origin + "/download/file/" + message.id;
      };
    },
  ]);
})();
