(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('bootstrapModal', ['$modal', function($modal) {
        return {
        	castUiConfirm : function(message, header) {
                var modalHtml = '<div class="modal-bg"><div class="modal-box"><a href="javascript:void(0);" class="modal-box__close" ng-click="cancel()"></a><p class="modal-box__catch">' + header + '</p>';
                modalHtml += '<p class="modal-box__text">' + message + '</p>';
                modalHtml += '<div class="modal-box__yorn"><a href="javascript:void(0);" class="modal-box__yorn__y" ng-click="ok()">はい</a><a href="javascript:void(0);" class="modal-box__yorn__n" ng-click="cancel()">いいえ</a></div></div></div>';

                return $modal.open({
                    template: modalHtml,
                    backdrop: 'static',
                    controller: function($scope, $modalInstance) {
                        $scope.ok = function() {
                            $modalInstance.close();
                        };

                        $scope.cancel = function() {
                            $modalInstance.dismiss();
                        };
                    }
                });
            },
            castUiAlert : function(message, header, button) {
                var modalHtml = '<div class="modal-bg"><div class="modal-box"><p class="modal-box__catch">' + (header ? header : '') + '</p>';
                modalHtml += '<p class="modal-box__text">' + (message ? message : '') + '</p>';
                modalHtml += '<a href="javascript:void(0);" class="modal-box__btn" ng-click="ok()">' + (button ? button : 'はい') + '</a></div></div>';

                return $modal.open({
                    template: modalHtml,
                    backdrop: 'static',
                    controller: function($scope, $modalInstance) {
                        $scope.ok = function() {
                            $modalInstance.close();
                        };
                    }
                });
            },
            recaptchaFalse : function(message, header) {
                var modalHtml = header ? '<div ' +
                    'style="font-family: HiraginoSans-W6;\n' +
                    '    font-weight: bold;\n' +
                    '    text-align: center;\n' +
                    '    font-size: 20px; margin-top: 34px\n">'
                    + header + '</div><style>.modal-dialog {width: 420px}</style>' : '';
                modalHtml += message ? '<div style="    font-family: HiraginoSans-W3;\n' +
                    '    text-align: center;\n' +
                    '    font-size: 14px; margin-top: 7px\n">' + message + '</div>' : '';
                modalHtml += '<div style="padding: 12px 19px 19px 297px; margin-top: 38px">' +
                    '<button class="btn" style="width: 103px;\n' +
                    '    height: 40px;background-color: #56b8b8; color: white" ng-click="ok()">はい</button></div>';

                return $modal.open({
                    template: modalHtml,
                    backdrop: 'static',
                    controller: function($scope, $modalInstance) {
                        $scope.ok = function() {
                            $modalInstance.close();
                        };
                    }
                });
            },
            confirm : function(message, header) {
                var modalHtml = header ? '<div class="modal-header">' + header + '</div>' : '';
                modalHtml += message ? '<div class="modal-body">' + message + '</div>' : '';
                modalHtml += '<div class="modal-footer"><button class="btn btn-primary" ng-click="ok()">はい</button><button class="btn btn-warning" ng-click="cancel()">いいえ</button></div>';

                return $modal.open({
                    template: modalHtml,
                    backdrop: 'static',
                    controller: function($scope, $modalInstance) {
                        $scope.ok = function() {
                            $modalInstance.close();
                        };

                        $scope.cancel = function() {
                            $modalInstance.dismiss();
                        };
                    }
                });
            },

            confirmNotification  : function(message, header) {
                var modalHtml = header ? '<div class="modal-header">' + header + '</div>' : '';
                modalHtml += message ? '<div class="modal-body">' + message + '</div>' : '';
                modalHtml += '<div class="modal-footer"><button class="btn btn-primary" ng-click="ok()">はい</button><button class="btn btn-warning" ng-click="cancel()">キャンセル</button></div>';

                return $modal.open({
                    template: modalHtml,
                    backdrop: 'static',
                    controller: function($scope, $modalInstance) {
                        $scope.ok = function() {
                            $modalInstance.close();
                        };

                        $scope.cancel = function() {
                            $modalInstance.dismiss();
                        };
                    }
                });
            },

            messageConfirm : function(message, header) {
                var modalHtml = header ? '<div class="modal-header">' + header + '</div>' : '';
                modalHtml += message ? '<div class="modal-body" style="text-align:center">' + message + '</div>' : '';
                modalHtml += '<div class="" style="margin-top: 10px;padding: 19px 20px 20px;text-align:center;"><button class="btn btn-default" style="border-radius:5px;border:solid 1px #000;width:20%;margin:10px;min-width:100px;" ng-click="cancel()">キャンセル</button><button class="btn btn-default" style="border-radius:5px;border:solid 1px #000;width:20%;margin:10px;min-width:100px;" ng-click="ok()">送信</button></div>';

                return $modal.open({
                    template: modalHtml,
                    backdrop: 'static',
                    controller: function($scope, $modalInstance) {
                        $scope.ok = function() {
                            $modalInstance.close();
                        };

                        $scope.cancel = function() {
                            $modalInstance.dismiss();
                        };
                    }
                });
            },
            alert : function(message, header, center = false) {
                var modalHtml = header ? `<div class="modal-header" style="font-weight: ${center ? 'normal':'bold'}">${header}</div>` : '';
                modalHtml += message ? '<div class="modal-body">' + message + '</div>' : '';
                if(center) {
                    modalHtml += '<div class="modal-footer text-center"><button class="btn btn-primary" ng-click="ok()">はい</button></div>';
                } else {
                    modalHtml += '<div class="modal-footer"><button class="btn btn-primary" ng-click="ok()">はい</button></div>';
                }
                if(center) {
                modalHtml = `<div style="text-align: center;">${modalHtml}</div>`
                }
                return $modal.open({
                    template: modalHtml,
                    backdrop: 'static',
                    controller: function($scope, $modalInstance) {
                        $scope.ok = function() {
                            $modalInstance.close();
                        };
                    }
                });
            },

            uploadAlert: function (header, line) {
        	    var message = '行数 ：';
                var modalHtml = header ? '<div class="modal-header csv-alert">' + header + '</div>' : '';
                modalHtml += message ? '<div class="modal-body csv-alert">' + message + line + '行目</div>' : '';
                modalHtml += '<div class="modal-footer csv-alert"><button class="btn btn-primary" ng-click="ok()">はい</button></div>';

                return $modal.open({
                    template: modalHtml,
                    backdrop: 'static',
                    controller: function ($scope, $modalInstance) {
                        $scope.ok = function () {
                            $modalInstance.close();
                        };
                    }
                });
            },

            messageAlert : function(message, header) {
                var modalHtml = header ? '<div class="modal-header">' + header + '</div>' : '';
                modalHtml += message ? '<div class="modal-body" style="text-align:center;margin-top:10px">' + message + '</div>' : '';
                modalHtml += '<div class="" style="margin-top: 10px;padding: 19px 20px 20px;text-align:center"><button class="btn btn-default" style="border-radius:5px;border:solid 1px #000;width:20%;margin:10px;min-width:100px;" ng-click="ok()">閉じる</button></div>';

                return $modal.open({
                    template: modalHtml,
                    backdrop: 'static',
                    controller: function($scope, $modalInstance) {
                        $scope.ok = function() {
                            $modalInstance.close();
                        };
                    }
                });
            },
            //helpモーダルを生成
            //helpMessage:「？」テキスト インサート 12px
            //exampleMessage:「？」テキスト 例文 14px
            //bottomSpace: exampleMessageの空白の大きさ
            //innerSpace: helpMessageとexampleMessageの間の空白の大きさ
            help : function(helpMessage, exampleMessage, header, bottomSpace, innerSpace) {
                var modalHtml = header ? '<div class="modal-header" style="padding: 15px 30px;"><img src="/images/client/icon_quest_green.png" alt="" style="margin: 0 5px 3px -10px;display:inline;width:auto;vertical-align: middle;" /></a>' + header + '<img src="/images/client/btn_close.png" alt="" ng-click="cancel()" style="cursor:pointer;margin: 0 5px 3px 0;position:absolute;right:20px;width:auto;vertical-align: middle;top:17px;" /></div>' : '';
                modalHtml += helpMessage ? '<div class="modal-body" style="white-space: pre-wrap;font-size:12px;">' + helpMessage + '</div>' : '';
                modalHtml += innerSpace ? '<div style="height:'+innerSpace+'px"></div>' : '';
                modalHtml += exampleMessage ?  '<div class="modal-body" style="padding-left:30px;white-space: pre-wrap;font-size:14px;">' + exampleMessage + '</div>' : '';
                modalHtml += bottomSpace ? '<div style="height:'+bottomSpace+'px"></div>' : '';
                modalHtml += '<div class="modal-footer"><button class="btn btn-warning" style="border-radius: 3px;box-shadow: inset 0 -1px 2px -1px rgba(0,0,0,0.2);padding: 10px 20px;color:#fff;border: solid 1px #999;color: #444;background: #fff;" ng-click="cancel()">閉じる</button></div>';

                return $modal.open({
                    template: modalHtml,
                    backdrop: 'static',
                    controller: function($scope, $modalInstance) {
                        $scope.ok = function() {
                            $modalInstance.close();
                        };

                        $scope.cancel = function() {
                            $modalInstance.dismiss();
                        };
                    }
                });
            },
            //hintモーダルを生成
            //exampleMessage:「？」テキスト 例文 14px
            //header: 「？」テキスト 見出し 14px 太字
            //bottomSpace: exampleMessageの空白の大きさ
            //innerSpace: helpMessageとexampleMessageの間の空白の大きさ
            hint : function(exampleMessage, header, bottomSpace, innerSpace) {
                var modalHtml = header ? '<div class="modal-header" style="padding: 15px 30px;font-size: 14px;font-weight: bold;">' + header + '</div>' : '';
                modalHtml += innerSpace ? '<div style="height:'+innerSpace+'px"></div>' : '';
                modalHtml += exampleMessage ?  '<div class="modal-body" style="padding-left:30px;white-space: pre-wrap;font-size:14px;">' + exampleMessage + '</div>' : '';
                modalHtml += bottomSpace ? '<div style="height:'+bottomSpace+'px"></div>' : '';
                modalHtml += '<div class="modal-footer"><button class="btn btn-warning" style="border-radius: 3px;box-shadow: inset 0 -1px 2px -1px rgba(0,0,0,0.2);padding: 10px 20px;color:#fff;border: solid 1px #999;color: #444;background: #fff;" ng-click="cancel()">閉じる</button></div>';

                return $modal.open({
                    template: modalHtml,
                    backdrop: 'static',
                    controller: function($scope, $modalInstance) {
                        $scope.cancel = function() {
                            $modalInstance.dismiss();
                        };
                    }
                });
            },
            //QRコード用モーダルを生成
            qrCode : function(qrCode, header) {
                var modalHtml = header ? '<div class="modal-header" style="padding: 15px 30px;">' + header + '<img src="/images/client/btn_close.png" alt="" ng-click="cancel()" style="cursor:pointer;margin: 0 5px 3px 0;position:absolute;right:20px;width:auto;vertical-align: middle;top:17px;" /></div>' : '';
                modalHtml += qrCode ? '<div class="modal-body" style="text-align:center">' + qrCode + '</div>' : '';
                modalHtml += '<div class="modal-footer"><button class="btn btn-warning" style="border-radius: 3px;box-shadow: inset 0 -1px 2px -1px rgba(0,0,0,0.2);padding: 10px 20px;color:#fff;border: solid 1px #999;color: #444;background: #fff;" ng-click="cancel()">閉じる</button></div>';

                return $modal.open({
                    template: modalHtml,
                    backdrop: 'static',
                    controller: function($scope, $modalInstance) {
                        $scope.ok = function() {
                            $modalInstance.close();
                        };

                        $scope.cancel = function() {
                            $modalInstance.dismiss();
                        };
                    }
                });
            },
            //HBLAB20210331 Add alert modal for client message
            clientAlert : function(message, header, button) {
                var modalHtml = '<div class="validationModal"><p class="modal-box__catch">' + (header ? header : '') + '</p>';
                modalHtml += '<p class="modal-box__text">' + (message ? message : '') + '</p>';
                modalHtml += '<a href="javascript:void(0);" class="modal-box__btn" ng-click="ok()">' + (button ? button : 'はい') + '</a></div>';

                return $modal.open({
                    template: modalHtml,
                    backdrop: 'static',
                    controller: function($scope, $modalInstance) {
                        $scope.ok = function() {
                            $modalInstance.close();
                        };
                    }
                });
            },
            // AnHV - Add loading modal
            loading : function(message, header) {
                var modalHtml = header ? '<div class="modal-header">' + header + '</div>' : '';
                modalHtml += message ? '<div class="modal-body">' + message + '</div>' : '';

                return $modal.open({
                    template: modalHtml,
                    backdrop: 'static',
                    controller: function($scope, $modalInstance) {
                        $scope.ok = function() {
                            $modalInstance.close();
                        };
                    }
                });
            },
            unlinkSystemConfirm : function(message, header) {
                var modalHtml = '<div class="modal-bg"><div class="modal-unlink-withlab-box"><a href="javascript:void(0);" class="modal-box__close" ng-click="cancel()"></a><p class="modal-unlink-withlab-box__catch">' + header + '</p>';
                modalHtml += '<p class="modal-unlink-withlab-box__text">' + message + '</p>';
                modalHtml += '<div class="modal-unlink-withlab-box__yorn"><a href="javascript:void(0);" class="modal-unlink-withlab-box__yorn__n" ng-click="cancel()">キャンセル</a><a href="javascript:void(0);" class="modal-unlink-withlab-box__yorn__y" ng-click="ok()">連携を解除</a></div></div></div>';

                return $modal.open({
                    template: modalHtml,
                    backdrop: 'static',
                    controller: function($scope, $modalInstance) {
                        $scope.ok = function() {
                            $modalInstance.close();
                        };

                        $scope.cancel = function() {
                            $modalInstance.dismiss();
                        };
                    }
                });
            },
            linkSystemConfirm : function(message, header) {
                var modalHtml = '<div class="modal-bg"><div class="modal-unlink-withlab-box"><a href="javascript:void(0);" class="modal-box__close" ng-click="cancel()"></a><p class="modal-unlink-withlab-box__catch">' + header + '</p>';
                modalHtml += '<p style="text-align: left;margin-bottom: 2rem;" class="modal-unlink-withlab-box__text">' + message;
                modalHtml += '<br/><span style="color: #0000ee;"><a style="border-bottom: 1px solid #0000ee;" href="https://guide.cloudcasting.jp/witlabopenidconnect/" target="_blank">詳しくはこちら</a></span></p>';
                modalHtml += '<div class="padding-oidc-info" style="display: flex;margin-bottom:1rem;">';
                modalHtml += '<input type="checkbox" id="check" ng-model="ctrl.checked" class="checkbox-withlab-term"></input>';
                modalHtml += '<label  style="float: left" for="check"></label>';
                modalHtml += '<p style=" display: flex; font-size: 13px ;padding-left: 10px;">';
                modalHtml += '<a href="https://guide.cloudcasting.jp/terms/" target="_blank" style="border-bottom: 1px solid #0000ee;color: #0000ee">利用規約</a>に同意</p></div>';
                modalHtml += '<div class="modal-unlink-withlab-box__yorn"><a href="javascript:void(0);" class="modal-unlink-withlab-box__yorn__n" ng-click="cancel()">キャンセル</a><a href="javascript:void(0);" ng-class="!ctrl.checked ? \'disabled\':\'\'" class="modal-unlink-withlab-box__yorn__y" ng-click="ok()">連携</a></div></div></div>';

                return $modal.open({
                    template: modalHtml,
                    backdrop: 'static',
                    controller: function($scope, $modalInstance) {
                        $scope.ok = function() {
                            $modalInstance.close();
                        };

                        $scope.cancel = function() {
                            $modalInstance.dismiss();
                        };
                    }
                });
            },
            importLess10RowError:  function(header, header2, message, p, f, t) {
                var modalHtml = header ? '<div class="modal-header csv-alert font-bold">' + header + '</div>' : '';
                if(p  || f) {
                   modalHtml += '<div class="modal-body" style="display: grid; grid-template-columns: repeat(1, minmax(0, 1fr)); gap: 8px;">';
                   modalHtml +=  `<div style="display: flex; gap: 8px;align-items: center;">
                    <div style="width: 20px;height: 20px;border-radius: 50%;align-items: center;background-color: greenyellow;display: flex;align-items: center;justify-content: center;">
                        <span class="entypo-check icon-ll" style="color: green;"></span>
                    </div>正常に登録した件数：${p}/${t}件
                    </div>` ;
                   modalHtml +=  `<div style="display: flex; gap: 8px;align-items: center;">
                                        <div style="width: 20px;height: 20px;border-radius: 50%;align-items: center;background-color: bisque;display: flex;align-items: center;justify-content: center;">
                                            <span class="entypo-cancel icon-ll" style="color: red;"></span>
                                        </div>エラー発生中の件数：${f}/${t}件
                                    </div>` ;
                   modalHtml += '</div>';
                }
                modalHtml += `<div class="modal-body" style="padding-top: 0px;font-weight: 600;">${ f <= 10 ? 'エラー発生中のデータ詳細' : '以下の行に無効なデータが含まれています。'}</div>`;
                if(f <= 10) {
                   const content = message.map((i, idx) =>
                    `<div style="padding-left: 20px;padding-right: 20px;">
                        <p>${i.lineNumber} 行目：</p>
                        <ul>
                            ${
                                i.errorMessage.map(({ key, message }) => '<li>'+key+': '+ message + '</li>').join("")
                            }
                        </ul>
                    </div>`
                   ).join("");
                   modalHtml += content;
                } else {
                     const content = message.slice(0,50).map(({ lineNumber }, idx) =>
                        `<li style="grid-column: span 1 / span 1;">${lineNumber} 行目</li>`
                        ).join(" ");
                     modalHtml += `<ul style="display: grid; grid-template-columns: repeat(5, minmax(0, 1fr)); gap: 4px;">${content}</ul>`;
                }
//                modalHtml += header2 ? '<div class="modal-body">' + header2 + '</div>' : '';
                modalHtml += '<div class="modal-footer csv-alert"><div class="csv-alert footer-ìnfo">エラー発生中の行でデータを再確認のうえ、もう一度登録してください。</div><button class="btn btn-primary" ng-click="ok()">はい</button></div>';

                return $modal.open({
                    template: modalHtml,
                    backdrop: 'static',
                    controller: function($scope, $modalInstance) {
                        $scope.ok = function() {
                            $modalInstance.close();
                        };

                        $scope.cancel = function() {
                            $modalInstance.dismiss();
                        };
                    }
                });
            }
        }
    }]);
})();