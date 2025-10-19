(function(){
    'use strict';

    var app = angular.module('BijinApp');
    //HBLab 20210303 Add $sce
    app.controller('JobDetailController',
        [ '$localStorage','$scope','$window', '$modal', '$sce', 'prefectureValue', 'genderValue', 'castGenreValue', '$timeout', 'jobResource', 'bootstrapModal', 'jobStatusDisplayValue', 'jobStatusGuideTextValue', 'subscriberStatusForClient', 'offerStatusForClient', 'jobSubscriberResource', 'errorHandler', 'messageResource', 'offerMessageResource', 'fileChecker', 'messageReplaceValue', 'messageReplaceValueEnterprise', 'messageReplaceValueWithAnchorTag', 'subscriberResource', 'modalResolver', 'settlementOrderResource', 'enterpriseSnsDraftResource', 'editClientMessageTemplateService', 'offerType', 'breakpointValue', 'stringUtil', 'jobDetailMap', 'jobDetailResource', '$modalInstance', 'urlSmallService', 'messageUrlService', '$http', 'checkCancelJobResource', 'cancelType',
        function( $localStorage,$scope,$window, $modal, $sce, prefectureValue, genderValue, castGenreValue, $timeout, jobResource, bootstrapModal, jobStatusDisplayValue, jobStatusGuideTextValue, subscriberStatusForClient, offerStatusForClient, jobSubscriberResource, errorHandler, messageResource, offerMessageResource, fileChecker, messageReplaceValue, messageReplaceValueEnterprise, messageReplaceValueWithAnchorTag, subscriberResource, modalResolver, settlementOrderResource, enterpriseSnsDraftResource, editClientMessageTemplateService, offerType, breakpointValue, stringUtil, jobDetailMap, jobDetailResource, $modalInstance, urlSmallService, messageUrlService, $http, checkCancelJobResource, cancelType) {
            var ctrl = this;
            var now = new Date();

            //ドメイン名を取得
            ctrl.domainNameGet = document.domain;

            //【UIリニューアル】URLから選択中のタブを取得
            ctrl.tabCode = location.search.substring(5);

            ctrl.prefectureValue = prefectureValue;
            ctrl.genderValue = genderValue;
            ctrl.castGenreValue = castGenreValue;
            ctrl.jobStatusDisplayValue = jobStatusDisplayValue;
            ctrl.jobStatusGuideTextValue = jobStatusGuideTextValue;
            ctrl.subscriberStatus = subscriberStatusForClient;
            ctrl.offerStatus = offerStatusForClient;
            ctrl.cancelType = cancelType;
            ctrl.disableSendMessage = false;
            // ctrl.job;
            ctrl.job;
            ctrl.show;
            ctrl.counts;
            // ctrl.client;
            ctrl.tagList;

            //【UIリニューアル】タブの切り替え用
            ctrl.displayDetailMode = 0;
            ctrl.displayCastDetailMode = 0;
            ctrl.displayPostDetailMode = 0;

            $scope.$storage = $localStorage.$default({
                displayDetailMode: 0,
                selectedCastId: null
            });
            ctrl.displayDetailMode = $scope.$storage.displayDetailMode;
            ctrl.selectedCastId = $scope.$storage.selectedCastId;

            ctrl.subscribers;
            ctrl.refinedSubscribers;
            ctrl.selectedCast;
            console.log({ jobDetailMap });

            ctrl.convertHTML = function (value) {
                if(value) {
                    return value.replace(/</g, '&lt;').replace(/>/g, '&gt;')
                }
            }

            $scope.redirect = function(isReport) {
                ctrl.changeDisplayCastConfigMode(3)
                if(isReport){
                    ctrl.changeDisplayPostMode(1);
                    ctrl.getListReport();
                }else{
                    ctrl.getPostDraftList()
                }
            };
            window.redirect = $scope.redirect;

            const urlSearchParams = new URLSearchParams(window.location.search);
            ctrl.isRedirect = urlSearchParams.get("redirect");
            ctrl.isReport= urlSearchParams.get("report");
            ctrl.isPost= urlSearchParams.get("post");

            //【UIリニューアル】初期処理
                ctrl.init = function( hasTaxCode, job, counts, offerItem, castList, client, typeId, tagList) {
                ctrl.hasTaxCode = hasTaxCode;
                ctrl.job = job;
                ctrl.counts = counts;
                ctrl.subscribers = castList;
                ctrl.refinedSubscribers = castList;
                ctrl.client = client;
                ctrl.typeId = typeId;
                ctrl.showDetailList = [];
                ctrl.showDetailCaption = [];
                ctrl.showDetailNote = [];

                ctrl.notificationCastExtraction(castList);
                ctrl.offerRejectNotification(ctrl.offerRejectList);

                if(tagList != null && tagList.length > 0) {
                    ctrl.tagList = tagList;
                }

                if (offerItem != null) {
                    // offerItemをマージ
                    ctrl.job.imageUsageNoLimit = offerItem.imageUsageNoLimit;
                    ctrl.job.imageUsageStart = offerItem.imageUsageStart;
                    ctrl.job.imageUsageEnd = offerItem.imageUsageEnd;
                    ctrl.job.acceptsSuggestions = offerItem.acceptsSuggestions;
                    ctrl.job.contentionScope = offerItem.contentionScope;
                    ctrl.job.contentionStart = offerItem.contentionStart;
                    ctrl.job.contentionEnd = offerItem.contentionEnd;
                    ctrl.job.informationRelease = offerItem.informationRelease;
                    ctrl.job.informationPlace = offerItem.informationPlace;
                    ctrl.job.snsUsage = offerItem.snsUsage;
                    ctrl.job.snsUrl = offerItem.snsUrl;
                    ctrl.job.snsPostCount = offerItem.snsPostCount;
                    ctrl.job.snsPostCondition = offerItem.snsPostCondition;
                    ctrl.job.snsPostConditionDetail = offerItem.snsPostConditionDetail;
                    ctrl.job.copyrightedMatterialPlaceDetail = offerItem.copyrightedMatterialPlaceDetail;
                    ctrl.job.copyrightedMatterialLimit = offerItem.copyrightedMatterialLimit;
                }

                // 表示用job
                ctrl.show = angular.copy(ctrl.job);

                ctrl.ageInRangeText = "年齢不問";

                if (ctrl.show.recruitmentAgeMin && ctrl.show.recruitmentAgeMax) {
                    ctrl.ageInRangeText = ctrl.show.recruitmentAgeMin + "歳 ～ " + ctrl.show.recruitmentAgeMax + "歳";
                } else if (ctrl.show.recruitmentAgeMin && !ctrl.show.recruitmentAgeMax) {
                    ctrl.ageInRangeText = ctrl.show.recruitmentAgeMin + "歳 ～ 上限なし";
                } else if (!ctrl.show.recruitmentAgeMin && ctrl.show.recruitmentAgeMax) {
                    ctrl.ageInRangeText = "下限なし ～ " + ctrl.show.recruitmentAgeMax + "歳";
                }
                
                // 【都道府県】IDを分割
                if (ctrl.job.workPrefectureId) {
                    var prefTempInit = true;
                    var workPrefectureIdArr = ctrl.job.workPrefectureId.split(",");
                    for (var i = 1;i <= 47;i++) {
                        ctrl.show["workPrefectureId" + i] = parseInt(workPrefectureIdArr[i - 1]) ? true : false;
                        if (prefTempInit) {
                        		prefTempInit = ctrl.show["workPrefectureId" + i]; // trueなら上書き、falseならそのまま。47個全てcheckしてtrueなら全国もtrue
                        }
                    }
                    ctrl.show["workPrefectureId0"] = prefTempInit;
                }
                
                // 依頼主で用意するもの
                if (ctrl.job.clientPreparation) {
                		var clientPreparationArr = ctrl.job.clientPreparation.split(',');
                		var textArray = [];
                		var etc = false;
                		for (var i = 0; i < clientPreparationArr.length; i++) {
                			var tmp = (parseInt(clientPreparationArr[i]) == 1) ? true : false;
                			if (tmp) {
                				var text = '';
                				if (i == 0) { text = 'その他'; etc = true; }
                				else if (i == 1) { text = 'なし' }
                				else if (i == 2) { text = '衣装'; }
                				else if (i == 3) { text = 'ヘアメイク'; }
                				else if (i == 4) { text = '昼食'; }
                				else if (i == 5) { text = '宿泊施設'; }
                				else if (i == 6) { text = '機材'; }
                				else if (i == 7) { text = 'PA エンジニア'; }
                				else if (i == 8) { text = 'マイク'; }
                				textArray.push(text);
                			}
                		}
                		ctrl.show.clientPreparation = textArray.join('、');
                		ctrl.show.clientPreparationEtc = etc;
                }

                if (ctrl.selectedCastId != null) {
                    for (var i = 0; i < ctrl.refinedSubscribers.length; i++) {
                        if (ctrl.refinedSubscribers[i].id == ctrl.selectedCastId) {
                            ctrl.selectCast(ctrl.refinedSubscribers[i]);
                        }
                    }
                } else {
                    if (ctrl.subscribers.length > 0) {
                        ctrl.selectCast(ctrl.subscribers[0]);
                    }
                }
                ctrl.setStatusCheck();

                $scope.$storage.selectedCastId = null;
               
                if($scope.$storage.displayMessageMode == 1) {
                    ctrl.selectCast(ctrl.getMessageCast());
                    if($scope.$storage.displayCastDetailMode == 3){
                        ctrl.changeDisplayCastConfigMode(3);
                    }else {
                        ctrl.changeDisplayCastConfigMode(2);
                    }
                    ctrl.slick();
                }
                $scope.$storage.displayMessageMode = 0;
                ctrl.slick();

                if (ctrl.isRedirect) {
                    ctrl.castPick = JSON.parse(localStorage.messageDetail);
                    for (var i = 0; i < ctrl.refinedSubscribers.length; i++) {
                        if (ctrl.refinedSubscribers[i].userId == ctrl.castPick.userId) {
                            ctrl.selectCast(ctrl.refinedSubscribers[i]);
                        }
                    }

                    if(ctrl.isReport) {
                        $scope.redirect(true);
                    }
                    if(ctrl.isPost) {
                        $scope.redirect(false);
                    }

                }
                    ctrl.checkStartCCInvoice();
                }

            ctrl.checkStartCCInvoice = function () {
                $http.get('/enterprise/api/get-start-cc-invoice-time').then(function (response) {
                    ctrl.startCCInvoiceTime = response.data;
                    if (new Date(ctrl.job.workStartDatetime) < new Date(ctrl.startCCInvoiceTime)) {
                        ctrl.isStartCCInvoice = false;
                    } else {
                        ctrl.isStartCCInvoice = true;
                    }
                });
            };

            // メッセージ可能なキャスト取得
            ctrl.getMessageCast = function() {
                for (var i = 0; i < ctrl.subscribers.length; i++) {
                    if (ctrl.job.jobType == 0
                        && ctrl.subscribers[i].subscriberStatus != 0
                        && ctrl.subscribers[i].subscriberStatus != 4) {
                        return ctrl.subscribers[i];
                    }
                    if (ctrl.job.jobType == 1
                        && (ctrl.subscribers[i].subscriberStatus == 7
                            || ctrl.subscribers[i].subscriberStatus == 8
                            || ctrl.subscribers[i].subscriberStatus == 9
                            || ctrl.subscribers[i].subscriberStatus == 10)) {
                        return ctrl.subscribers[i];
                    }
                }
            }

            //【UIリニューアル】指名案件のステータス状態を確認する
            ctrl.isOfferStatusCondition = function(){
                var flag = false;

                for (var i=0; i<ctrl.refinedSubscribers.length; i++) {
                    if (ctrl.refinedSubscribers[i].subscriberStatusText!=null) {
                        flag = true;
                        break;
                    }
                }
                return flag;
            }

            // 指名案件拒否　通知フラグ有効Cast絞り込み
            ctrl.notificationCastExtraction = function(castList) {
                // フラグ有効Cast抽出
                ctrl.offerRejectList = [];
                castList.forEach((cast) => {
                    if(cast.offerReject != null && (cast.subscriberStatus == 2 || cast.subscriberStatus == 3 || cast.subscriberStatus == 4 ) && cast.offerReject.clientNotificationFlg == 1){
                        cast.offerRejectCreated = cast.offerReject.created;
                        ctrl.offerRejectList.push(cast);
                    }
                });
                // 抽出結果を回答順に並べ替え
                ctrl.offerRejectList.sort(function(a, b){
                    return a.offerReject.created - b.offerReject.created;
                });
            }

            // 指名案件拒否通知
            ctrl.offerRejectNotification = function (offerRejectCastList) {
                if (offerRejectCastList != null && offerRejectCastList.length > 0) {
                    $modal.open({
                        templateUrl: 'modal_reject_detail',
                        controller: 'RejectDetailModalController as ctrl',
                        size: 'lg',
                        backdrop: 'static',
                        resolve: {
                            cast: function(){
                                return angular.copy(offerRejectCastList[0]);
                            }
                        }
                    }).result.then(
                        function () {
                            // Close
                        },
                        function () {
                            // Dismiss
                            offerRejectCastList.shift();
                            ctrl.offerRejectNotification(offerRejectCastList);
                        }
                    );
                }
            }

            // 不成立詳細モーダル
            ctrl.openRejectDetailModal = function (cast) {
                $modal.open({
                    templateUrl: 'modal_reject_detail',
                    controller: 'RejectDetailModalController as ctrl',
                    size: 'lg',
                    backdrop: 'static',
                    resolve: {
                        cast: function(){
                            return angular.copy(cast);
                        }
                    }
                });
            }

            //【UIリニューアル】案件ステータス表示
            ctrl.addJobStatusText = function(job) {
                var statusArea = document.getElementById('jobStatus');
                var statusElem = angular.element(statusArea);

                if (job.jobType == 0) {
                    if (job.jobStatusCode == 1) {
                        // 下書き
                        statusElem.attr('class', 'offer-head-project__status--white');
                    } else if (job.jobStatusCode == 2 || job.jobStatusCode == 3 || job.jobStatusCode == 11) {
                        // 取下げ / 否認
                        statusElem.attr('class', 'offer-head-project__status--gray');
                    } else {
                        // 進行中の募集
                        statusElem.attr('class', 'offer-head-project__status--green');
                    }
                } else {
                    if (job.jobStatusCode == 1) {
                        // 下書き
                        statusElem.attr('class', 'offer-head-project__status--white');
                    } else if (job.jobStatusCode == 2 || job.jobStatusCode == 3 || job.jobStatusCode == 13 || job.jobStatusCode == 14 || job.jobStatusCode == 11) {
                        // 取下げ / 否認 / 不成立（キャスト） / 不成立（回答期限） / 完了
                        statusElem.attr('class', 'offer-head-project__status--gray');
                    } else {
                        // 進行中の指名
                        statusElem.attr('class', 'offer-head-project__status--orange');
                    }
                }
                return ctrl.jobStatusDisplayValue[job.jobStatusCode];
            }

            //【UIリニューアル】応募者ステータス表示編集
            ctrl.getSubscriberStatusText = function(subscriberStatus, settlementOrder) {
                var status = subscriberStatus;
                if (status == 2 && settlementOrder) {
                    status = 5;
                }
                return ctrl.subscriberStatus[status];
            }

            ctrl.getOfferStatusText = function(offerStatus, recruitmentEndDatetime) {
                let now = new Date();
                let timestamp = now.getTime();
                if (offerStatus == 6) {
                    if (recruitmentEndDatetime < timestamp) {
                        return '回答期限切れ';
                    }
                    return '回答待ち';
                }
                return ctrl.offerStatus[offerStatus];
            }

            // 【UIリニューアル】ステータスバー表示
            ctrl.setStatusBarImg = function(job) {
                // 下書き / 事務局取下げ / 事務局否認 / 完了 / 不成立（キャスト） / 不成立（回答期限）
                if (job.jobStatusCode == 1 || job.jobStatusCode == 2 || job.jobStatusCode == 3 || job.jobStatusCode == 11 || job.jobStatusCode == 13 || job.jobStatusCode == 14) {
                    return "status copy 10.png";
                } else {
                    if (job.jobType == 0) {
                        // 稼働開始日後
                        if (job.workStartDatetime < now) {
                            return "status copy 8.png";
                        // 掲載終了日後
                        } else if (job.recruitmentEndDatetime < now) {
                            return "status copy 6.png";
                        // 掲載開始日後
                        } else if (job.recruitmentStartDatetime < now) {
                            return "status copy 4.png";
                        // 申請中～掲載開始
                        } else {
                            return "status copy 2.png";
                        }
                    } else {
                        // 稼働開始日後
                        if (job.workStartDatetime < now) {
                            return "status copy 17.png";
                        // 掲載終了日後
                        } else if (job.recruitmentEndDatetime < now) {
                            return "status copy 15.png";
                        // 掲載開始日後
                        } else if (job.recruitmentStartDatetime < now) {
                            return "status copy 13.png";
                        // 申請中～掲載開始
                        } else {
                            return "status copy 11.png";
                        }
                    }
                }
            }

            ctrl.messageList={};
            //【UIリニューアル】メッセージ詳細取得
            ctrl.getMessageList = async function(subscriberId) {

                let res;
                // 詳細を取得
                if(ctrl.job.jobType == 0 && subscriberId != null) {
                    res = await messageResource.query({id: subscriberId}, function(data){
                        ctrl.messageList = data;
                        // PDFかチェック
                        for (var i = 0; i < ctrl.messageList.length; i++) {
                            ctrl.messageList[i].hasPdf = fileChecker.isPdf(ctrl.messageList[i].img);
                            ctrl.messageList[i].hasPicture = fileChecker.isPicture(ctrl.messageList[i].img);

                        }
                    }, function(err){
                        errorHandler.handle(err);
                    });
                } else if (ctrl.job.jobType == 1 && subscriberId != null)  {
                  res =  await offerMessageResource.query({id: subscriberId}, function(data){
                        ctrl.messageList = data;
                        for (var i = 0; i < ctrl.messageList.length; i++) {
                            ctrl.messageList[i].hasPdf = fileChecker.isPdf(ctrl.messageList[i].img);
                            ctrl.messageList[i].hasPicture = fileChecker.isPicture(ctrl.messageList[i].img);
                        }
                    }, function(err){
                    errorHandler.handle(err);
                    });
                }
                return res;
            }

            ctrl.draftList = []
            ctrl.getPostDraftList = function() {
                // 詳細を取得
                enterpriseSnsDraftResource.getListDraft({jobId: ctrl.job.id, modelId: ctrl.selectedCast.userId}, function(data){
                    ctrl.draftList = data.data;
                    ctrl.setValueDetail();
                    ctrl.setShowCaption();
                    ctrl.setShowNote();
                    ctrl.slick();
                }, function(err){
                    errorHandler.handle(err);
                });
            }

            ctrl.reportList = []
            ctrl.getListReport = function() {
                // 詳細を取得
                enterpriseSnsDraftResource.getListReport({jobId: ctrl.job.id, modelId: ctrl.selectedCast.userId, isGetAll: false}, function(data){
                    ctrl.reportList = data.data;
                }, function(err){
                    errorHandler.handle(err);
                });
            }

            ctrl.detailReport = []
            ctrl.getDetailReport = function() {
                // 詳細を取得
                ctrl.reportList.map((item)=> {
                    enterpriseSnsDraftResource.getDetailReport({snsPostReportId: item.snsPostReportId, jobId: ctrl.job.id, modelId: ctrl.selectedCast.userId}, function(data){
                        ctrl.detailReport.push(data.data);
                    }, function(err){
                        errorHandler.handle(err);
                    });
                })
            }

            ctrl.setValueDetail = function () {
                if (ctrl.draftList.length != 0) {
                    ctrl.draftList.forEach((item) => {
                        if (item.status == 1) {
                            ctrl.showDetailList.push(item.snsPostDraftId)
                        }
                    })
                }
            }

            ctrl.setShowCaption = function () {
                if (ctrl.draftList.length != 0) {
                    ctrl.draftList.forEach((item) => {
                        if (item.caption && item.caption.length > 270) {
                            ctrl.showDetailCaption.push(item.snsPostDraftId)
                        }
                    })
                }
            }

            ctrl.setShowNote = function () {
                if (ctrl.draftList.length != 0) {
                    ctrl.draftList.forEach((item) => {
                        if (item.note && item.note.length > 270) {
                            ctrl.showDetailNote.push(item.snsPostDraftId)
                        }
                    })
                }
            }

            ctrl.showDetailCaptionMore = function (_id) {
                const check = ctrl.showDetailCaption.some((id, index) => {
                    if (_id == id) {
                        ctrl.showDetailCaption.splice(index, 1)
                      return true
                    }
                    return false
                    })
                    if (!check) {
                        ctrl.showDetailCaption.push(_id)
                }
            }

            ctrl.showDetailNoteMore = function (_id) {
                const check = ctrl.showDetailNote.some((id, index) => {
                    if (_id == id) {
                        ctrl.showDetailNote.splice(index, 1)
                      return true
                    }
                    return false
                    })
                    if (!check) {
                        ctrl.showDetailNote.push(_id)
                }
            }

            ctrl.showDetail = function (_id) {
                const check = ctrl.showDetailList.some((id, index) => {
                    if (_id == id) {
                        ctrl.showDetailList.splice(index, 1)
                      return true
                    }
                    return false
                    })
                    if (!check) {
                        ctrl.showDetailList.push(_id)
                }
            }

            ctrl.openModalReSubmit = function(draftDetail) {
                var instance = $modal.open({
                    templateUrl: 'modal_response_resubmit',
                    controller: 'ResponseResubmitController as ctrl',
                    size: 'max600',
                    resolve: {
                        job : function () {
                            return angular.copy(ctrl.job);
                        },
                        subscriber : function () {
                            return angular.copy(ctrl.selectedCast);
                        },
                        draftDetail : function () {
                            return angular.copy(draftDetail)
                        }
                    }
                });

                instance.result.then(function(){
                    ctrl.getJob();
                });
            }

            ctrl.openModalNoReSubmit = function(draftDetail) {
                var instance = $modal.open({
                    templateUrl: 'modal_response_noresubmit',
                    controller: 'ResponseNoResubmitController as ctrl',
                    size: 'max600',
                    resolve: {
                        job : function () {
                            return angular.copy(ctrl.job);
                        },
                        subscriber : function () {
                            return angular.copy(ctrl.selectedCast);
                        },
                        draftDetail : function () {
                            return angular.copy(draftDetail)
                        }
                    }
                });

                instance.result.then(function(){
                    ctrl.getJob();
                });
            }

            ctrl.openModalNoEdit = function(draftDetail) {
                var instance = $modal.open({
                    templateUrl: 'modal_response_noedit',
                    controller: 'ResponseNoEditController as ctrl',
                    size: 'max600',
                    resolve: {
                        job : function () {
                            return angular.copy(ctrl.job);
                        },
                        subscriber : function () {
                            return angular.copy(ctrl.selectedCast);
                        },
                        draftDetail : function () {
                            return angular.copy(draftDetail)
                        }
                    }
                });

                instance.result.then(function(){
                    ctrl.getJob();
                });
            }

            ctrl.convertDateToJP = function (date) {
				if (date == "" || date == null || date == undefined) {
					return "";
				}

				let dateTime = date.split(' ')
				let yearMonthDay = dateTime[0];
				let time = dateTime[1];
				let year = yearMonthDay.split('-')[0];
				let month = yearMonthDay.split('-')[1];
				let day = yearMonthDay.split('-')[2];
				let hour = time.split(':')[0];
				let minute = time.split(':')[1];

				return `${year}/${month}/${day}　${hour}:${minute}`;
			}

            ctrl.clickCheckDraft = function () {
                ctrl.slick();
                ctrl.changeDisplayCastConfigMode(3);
            }

            ctrl.slick = function () {
                // slick表示
                $timeout(function () {
                    var elements = document.getElementsByClassName('draft-slide__list');
                    if (elements.length > 0) {
                        for (var i = 0; i < elements.length; i++) {
                            var element = elements[i];
                            $(element).slick({
                                autoplay: true,
                                autoplaySpeed: 1000,
                                arrows: true,
                                dots: true,
                                // infinite: true,
                                customPaging: function(slick,index) {
                                    var targetImage = slick.$slides.eq(index).find('img').attr('src');
                                    return '<img class="img-slide" src=" ' + targetImage + ' "/>';
                                }
                            });
                        }
                    }
                });

            }

            $scope.openSlide = function (id) {
                var linkElement = document.getElementById(`imageinsight${id}0`);

                if (linkElement) {
                    linkElement.click();
                }
            }


            //【UIリニューアル】報酬増額中フラグ取得
            ctrl.getIsOpenFlag = function(subscriberId) {
                messageResource.getIncreaseRemunerationOpenFlag({id: subscriberId,jobType: ctrl.job.jobType},
                    function (data) {
                        ctrl.isOpen = data.isopen;
                    }, function (err) {
                        errorHandler.handle(err);
                    }
                );
            }

            //【UIリニューアル】キャスト選択時
            ctrl.selectCast = function(cast) {
                ctrl.selectedCast = cast;
                ctrl.selectedCastId = cast.id;
                ctrl.setExperienceList(cast.experience);
                ctrl.getIsOpenFlag(cast.id);
                ctrl.displayCastDetailMode = 0;

                var genretagImgArray = [];  //タグ画像
                var negativeImgArray = [];  //悪印象タグ
                var genretagArray = [];     //タグのみ
                ctrl.blacklistFlag = false;
                //HBLab 20210303 Add value for video
                if (cast.movie != null){
                    var moviePass = "/uploaded/subscriber/" + cast.id + "/" + cast.movie;
                    ctrl.moviePass = $sce.trustAsResourceUrl(moviePass);
                }

                ctrl.selectedCast.genretags.sort(function(a,b){
                    if(a.upddate >= b.upddate) return -1;
                    if(a.upddate <= b.upddate) return 1;
                    return 0;
                });

                for(var i=0 ;i < ctrl.selectedCast.genretags.length;i++){
                    //ネガティブタグの処理
                    if(ctrl.selectedCast.genretags[i].displayAreaCastManagement != 0){
                        if(ctrl.selectedCast.genretags[i].negativeFlag == 1){
                            negativeImgArray.push(ctrl.selectedCast.genretags[i]);
                            ctrl.blacklistFlag = true;
                        }else{
                            if(ctrl.selectedCast.genretags[i].mainImg != null){
                                if(genretagImgArray.length < 3 ){
                                    genretagImgArray.push(ctrl.selectedCast.genretags[i]);
                                }else{
                                    genretagArray.push(ctrl.selectedCast.genretags[i]);
                                }
                            }else{
                                genretagArray.push(ctrl.selectedCast.genretags[i]);
                            }
                        }
                    }
                }
                ctrl.displayTagImage = genretagImgArray;
                ctrl.displayTag = genretagArray;
                ctrl.negativeTagImg = negativeImgArray;
                if(ctrl.job?.id && cast.userId) {
                    ctrl.checkCancelJob(ctrl.job.id, cast.userId);
                } else {
                    ctrl.disableSendMessage = false;
                }
            }

            ctrl.checkCancelJob = function (jobId, modelId) {
                checkCancelJobResource.getPage({ jobId, modelId }, function (data) {
                    ctrl.disableSendMessage = data.jobCancel;
                }, function (err) {
                    ctrl.disableSendMessage = false;
                })
            };
            //【UIリニューアル】オファー詳細 ⇔ キャスト管理
            ctrl.changeDisplayMode = function(mode) {
                ctrl.slick();
                ctrl.displayDetailMode = mode;
                $scope.$storage.displayDetailMode = mode;
                ctrl.displayCastDetailMode = 0;
                ctrl.selectCast(ctrl.selectedCast);
            }

            //【UIリニューアル】投稿の下書き ⇔ 投稿報告
            ctrl.changeDisplayPostMode = function(mode) {
                ctrl.slick();
                ctrl.displayPostDetailMode = mode;
                $scope.$storage.displayPostDetailMode = mode;
            }

            //【UIリニューアル】プロフィール ⇔ エントリー詳細 ⇔ メッセージ ⇔ 提出物チェック
            ctrl.changeDisplayCastConfigMode = async function (mode) {
                if (mode == 2) {
                   let a =  await ctrl.getMessageList(ctrl.selectedCast.id);
                   console.log(a)
                    $timeout(function () {
                        ctrl.scroll();
                    }, 500)
                }
                ctrl.displayCastDetailMode = mode;
                ctrl.slick();
                $scope.$storage.displayCastDetailMode = mode;
            }

            // キャストジャンル表示
	        ctrl.displayCastGenre = function(cast) {
	        	var castGenreText = "";
	        	for (var i = 0; i < cast.castGenreIdList.length; i++) {
	        		if (i == cast.castGenreIdList.length - 1) {
	        			castGenreText += ctrl.castGenreValue[cast.castGenreIdList[i]];
	        		} else {
	        			castGenreText += ctrl.castGenreValue[cast.castGenreIdList[i]] + " / ";
	        		}
	        	}
	        	return castGenreText;
	        }

            //【UIリニューアル】活動経験リスト作成
            ctrl.setExperienceList = function(experience){
                if(experience != null){
                    ctrl.experienceList = experience.split(",");
                }
            }

            //【UIリニューアル】YouTubeサムネイル表示
            ctrl.setYoutubeImg = function (youtubeUrl) {

                //「https://youtu.be/youtubeID」からyoutubeIDを取得する
                var regExp = new RegExp( "https://youtu.be/", "g" ) ;
                var youtubeId = youtubeUrl.replace(regExp,"");
                //「http://youtu.be/youtubeID」からyoutubeIDを取得する
                if(youtubeId == youtubeUrl){
                    regExp = new RegExp( "http://youtu.be/", "g" ) ;
                    youtubeId = youtubeUrl.replace(regExp,"");
                }
                //「https://www.youtube.com/watch?v=youtubeID」からyoutubeIDを取得する
                if(youtubeId == youtubeUrl){
                    youtubeId = youtubeUrl.match(/\?v=([^&]+)/);
                    return ctrl.youtubeImgUrl = "http://i.ytimg.com/vi/" + youtubeId[1] + "/mqdefault.jpg";
                }
                return ctrl.youtubeImgUrl = "http://i.ytimg.com/vi/" + youtubeId + "/mqdefault.jpg";
            }

            //【UIリニューアル】YouTubeURL設定
            ctrl.setYoutubeUrl = function (youtubeUrl) {

                //「https://youtu.be/youtubeID」からyoutubeIDを取得する
                var regExp = new RegExp( "https://youtu.be/", "g" ) ;
                var youtubeId = youtubeUrl.replace(regExp,"");
                //「http://youtu.be/youtubeID」からyoutubeIDを取得する
                if(youtubeId == youtubeUrl){
                    regExp = new RegExp( "http://youtu.be/", "g" ) ;
                    youtubeId = youtubeUrl.replace(regExp,"");
                }
                //「https://www.youtube.com/watch?v=youtubeID」からyoutubeIDを取得する
                if(youtubeId == youtubeUrl){
                    youtubeId = youtubeUrl.match(/\?v=([^&]+)/);
                    return ctrl.youtubeModalUrl = "https://www.youtube.com/embed/" + youtubeId[1] + "?autoplay=1";
                }
                return ctrl.youtubeModalUrl = "https://www.youtube.com/embed/" + youtubeId + "?autoplay=1";
            }

            //【UIリニューアル】YouTubeモーダル制御
            $scope.$watch("ctrl.youtubeModalUrl", function (newValue, oldValue) {
                $timeout(function() {
                //Youtubeのモーダル
                $('.movie-block__youtubeModal').magnificPopup({
                    type: 'iframe',
                    iframe: {
                        markup: '<div class="mfp-iframe-scaler">'+
                            '<div class="mfp-close"></div>'+
                            '<iframe class="mfp-iframe" frameborder="0" allowfullscreen=""></iframe>'+
                            '</div>',
                        patterns: {
                            youtube: {
                                index: 'youtube.com/',
                                id: 'v=',
                                src: ctrl.youtubeModalUrl
                            }
                        },
                        srcAction: 'iframe_src',
                    }
                });
                });
            });

            $scope.$watch("ctrl.selectedCast.youtubeUrl", function (newValue, oldValue) {
                if (newValue) {
                    var youtubeUrl = newValue;
                    ctrl.setYoutubeImg(youtubeUrl);
                    ctrl.setYoutubeUrl(youtubeUrl);
                }
            });

            ctrl.hasMarriage = function (boolean) {
                if(boolean){
                    return "既婚"
                }else{
                    return "未婚"
                }
            }

            ctrl.booleanToString = function(code){
                if(code){
                    return "あり";
                }else{
                    return "なし";
                }
            }

            ctrl.productionCheck = function(model){
                if(model.productionAffiliation){
                    if(model.productionName){
                        return model.productionName;
                    }else{
                        return '---';
                    }
                }else{
                    return "なし";
                }
            }

            ctrl.addUrl = function() {
                if (!ctrl.message) {
                    ctrl.message = "";
                }
                ctrl.message += ctrl.messageReplaceValue.link.start +ctrl.messageUrl + ctrl.messageReplaceValue.link.end;
            }

            //【UIリニューアル】メッセージ定型文タイトル取得
            ctrl.templateType = editClientMessageTemplateService.templateType;

            //【UIリニューアル】メッセージ定型文取得
            ctrl.templateSelect = function(){
                if(ctrl.selectedCast.nickname == null){
                    ctrl.selectedCast.nickname = ctrl.selectedCast.subscriberNickname;
                }
                var template = editClientMessageTemplateService.getMessageTemplate(ctrl.job.templateType, ctrl.job.jobName, ctrl.selectedCast.nickname);
                ctrl.message = template;
            }

            //【UIリニューアル】応募者絞り込み
            ctrl.getRefinedSubscribers = function(castName, status) {
                var subscribers = ctrl.subscribers;
                var tempSubscribers = [];
                var refinedSubscribers = [];
                if (castName) {
                    for (var i = 0; i < subscribers.length; i++) {
                        if (subscribers[i].nickname.match(castName)) {
                            tempSubscribers.push(subscribers[i]);
                        }
                    }
                } else {
                    tempSubscribers = subscribers;
                }
                if (status) {
                    for (var i = 0; i < tempSubscribers.length; i++) {
                        if (ctrl.checkStatus(tempSubscribers[i].subscriberStatus.toString(), tempSubscribers[i].settlementStatus.toString(), status)) {
                            refinedSubscribers.push(tempSubscribers[i]);
                        }
                    }
                } else {
                    refinedSubscribers = tempSubscribers;
                }
                ctrl.refinedSubscribers = refinedSubscribers;
                if (ctrl.refinedSubscribers.length > 0) {
                    ctrl.selectCast(ctrl.refinedSubscribers[0]);
                }
            }

            //【UIリニューアル】キャスト名（部分一致）入力したとき
            ctrl.getRefinedSubscribersByCastName = function(keyCode, castName, status) {
                if (keyCode == 13) {
                    ctrl.getRefinedSubscribers(castName, status);
                }
            }

            // 送信
            ctrl.send = function() {
                // replace url with link tag
                ctrl.message = messageUrlService.replaceURLs(ctrl.message);
                // HBLAB 210210525 Validate file
                if (!fileChecker.validateFile(ctrl.img)) {
                    $modal.open({
                        templateUrl: 'job_message_alert_modal',
                        controller: 'AlertModalController as ctrl',
                        size:'max420'
                    });
                    return false;
                }
                bootstrapModal.confirm('メッセージを送信します。よろしいですか？', 'メッセージ送信').result.then(function () {
                    // PDFファイル名難読化
                    if (ctrl.img && fileChecker.isPdf(ctrl.img)) {
                        ctrl.img.changedName = stringUtil.generateRandomString(12);
                        ctrl.img.nameHasChanged = true;
                    }

                    var nowDate = new Date();
                    var request_id = ctrl.selectedCast.id;
                    ctrl.messageSendData = {
                        clientId : ctrl.job.clientId,
                        senderId : ctrl.job.clientId,
                        receiverId : request_id,
                        subscriberNickname : ctrl.selectedCast.nickname,
                        clientName : ctrl.job.clientName,
                        message : ctrl.message,
                        img: ctrl.img,
                        senderDatetime : nowDate,
                        senderType : 1
                    }
                    if(ctrl.job.jobType == 0) {
                        ctrl.messageSendData.subscriberId = request_id;
                        $scope.$storage.selectedCastId = ctrl.selectedCast.id;
                        messageResource.edit(ctrl.messageSendData, function (data) {
                            bootstrapModal.alert('メッセージが送信されました').result.then(function () {
                                ctrl.img = null;
                                ctrl.message = null;
                                ctrl.changeDisplayCastConfigMode(2);
                            });
                        }, function (err) {
                            errorHandler.handle(err);
                        });
                    } else {
                        ctrl.messageSendData.offerId = request_id;
                        $scope.$storage.selectedCastId = ctrl.selectedCast.id;
                        offerMessageResource.edit(ctrl.messageSendData, function (data) {
                            bootstrapModal.alert('メッセージが送信されました').result.then(function () {
                                ctrl.img = null;
                                ctrl.message = null;
                                ctrl.changeDisplayCastConfigMode(2);
                            });
                        }, function (err) {
                            errorHandler.handle(err);
                        });
                    }
                }, function (err) {
                    errorHandler.handle(err);
                });
            };

            ctrl.messageReplaceValue = messageReplaceValue;
            ctrl.messageReplaceValueEnterprise = messageReplaceValueEnterprise;
            ctrl.messageReplaceValueWithAnchorTag = messageReplaceValueWithAnchorTag;
            //【UIリニューアル】リンクURLを反映
            ctrl.addUrlMessage = function(keyCode){
                if (keyCode == 13) {
                    if(!ctrl.message){
                        ctrl.message = "";
                    }
                    var caret =  ctrl.messageCaret.get;
                    var text = ctrl.message;
                    if(ctrl.messageUrl){
                        if(caret){
                            var former = text.slice(0,caret)
                            var latter = text.slice(caret)
                            ctrl.message = former + ctrl.messageReplaceValue.link.start +ctrl.messageUrl+ ctrl.messageReplaceValue.link.end +  latter;
                        }else{
                            ctrl.message += ctrl.messageReplaceValue.link.start +ctrl.messageUrl + ctrl.messageReplaceValue.link.end;
                        }
                    }
                    ctrl.messageUrl = null;
                    $('#urlArea').hide();
                }
            }

            //【UIリニューアル】リンクURLテキストボックス制御
            ctrl.displayUrlTextArea = function() {
                if ($('#urlArea').css('display') == 'none') {
                    $('#urlArea').show();
                } else {
                    $('#urlArea').hide();
                }
            }

            //【UIリニューアル】画像取り消し
            ctrl.removeImage = function() {
                ctrl.img = null;
                document.getElementById("picture").value = "";
            }

            //【UIリニューアル】報酬増額画面
            ctrl.openAddFeeModal = function () {
                ctrl.selectedCast.job = ctrl.job;
                if (ctrl.job.jobType == 0) {
                    ctrl.selectedCast.subscriberId = ctrl.selectedCast.id;
                } else {
                    ctrl.selectedCast.offerId = ctrl.selectedCast.id;
                }
                $modal.open({
                    templateUrl: 'modal_increase',
                    controller: 'AddFeeController as ctrl',
                    size: 'max600',
                    resolve: {
                        subscriber : function () {
                            return angular.copy(ctrl.selectedCast);
                        },
                        message : function () {
                            return angular.copy(ctrl.selectedCast);
                        }
                    }
                });
            };

            //【UIリニューアル】編集
            ctrl.edit = function (job, flag) {

                if (job.jobType == 0) {
                    if (flag) {
                        $timeout(function () {
                            $window.location.href = '/enterprise/offer-recruit/' + job.jobToken + '?mode=copy';
                        }, 100)
                    } else {
                        $timeout(function () {
                            $window.location.href = '/enterprise/offer-recruit/' + job.jobToken + '?mode=edit';
                        }, 100)
                    }
                } else {
                    $timeout(function () {
                        $window.location.href = '/enterprise/offer-nominate/1/' + job.jobToken;
                    }, 100)
                }
            }

            //【UIリニューアル】合否判定用のsubscriberを作成
            ctrl.editSubscriber = function() {
                var subscriber = new Object();
                subscriber.id = parseInt(ctrl.selectedCast.id, 10);
                subscriber.subscriberId = parseInt(ctrl.selectedCast.id, 10);
                subscriber.imagePath = ctrl.selectedCast.imagePath;
                subscriber.nickname = ctrl.selectedCast.nickname;
                subscriber.subscriberStatus = ctrl.selectedCast.subscriberStatus;
                subscriber.subscriberStatusText = ctrl.selectedCast.subscriberStatusText;
                subscriber.version = parseInt(ctrl.selectedCast.version, 10);
                return subscriber;
            }

            //【UIリニューアル】ステータス更新
            ctrl.openUpdateStatusModal = function() {
                if (!ctrl.status) {
                    bootstrapModal.alert('ステータスが選択されていません');

                } else {
                    var subscriber = ctrl.editSubscriber();
                    subscriber.subscriberStatus = ctrl.status;
                    $scope.$storage.selectedCastId = ctrl.selectedCast.id;
                    let modal = $modal.open({
                        templateUrl: 'modal_job_status_update',
                        controller: 'JobStatusUpdateController as ctrl',
                        size: 'lg',
                        resolve: {
                            subscriber : function () {
                                return angular.copy(subscriber);
                            },
                            subscriberForm : function () {
                                return angular.copy(null);
                            },
                            status : function () {
                                return angular.copy(ctrl.status);
                            }
                        }
                    });

                    modal.result.then(function() {

                    }, function() {
                        ctrl.getJob();
                    })
                }
            }

            // 合格者数確認
            ctrl.subscriberSettlementEnable = function(){
                return ctrl.settlementEnableCount > 0;
            }
            
            //【UIリニューアル】ステータスチェック
            ctrl.setStatusCheck = function(){
                // 一括処理用
                ctrl.statusCheckLength = 0;
                ctrl.statusCheckArr = [];
                ctrl.statusCheckedValue = null;
                if(ctrl.job.subscriberNumber != 0) {
                    ctrl.subscriberCheckStatusApp = ctrl.job.subscriberCheckStatusApp;
                    ctrl.subscriberCheckStatusPass = ctrl.job.subscriberCheckStatusPass;
                    ctrl.subscriberCheckStatusSub = ctrl.job.subscriberCheckStatusSub;
                }

                var statusParam = [2];
                if(ctrl.job.jobType == 1){
                    statusParam = [8,9];
                }
                // 応募者合格者総数を取得する
                jobSubscriberResource.getSubscriberStatusCount({id: ctrl.job.id, statuses: statusParam, settlementStatuses: [0], jobType: ctrl.job.jobType}, function (data) {
                    ctrl.settlementEnableCount = data.result;
                }, function (err) {
                    errorHandler.handle(err);
                });
                // END 一括処理用
            }

            //【UIリニューアル】決済後の増額決済詳細画面遷移（カード以外）
            ctrl.openJobAddInvoiceDetailModal = function (messageId) {
                ctrl.selectedCast.messageId = messageId;
                $modal.open({
                    templateUrl: 'modal_increase_invoice_detail',
                    controller: 'JobAddInvoiceDetailsController as ctrl',
                    size: 'max600',
                    resolve: {
                        job : function () {
                            return angular.copy(ctrl.job);
                        },
                        subscriber : function () {
                            return angular.copy(ctrl.selectedCast);
                        },
                        settlement : modalResolver.resolve(function(){
                            if(ctrl.job.jobType == 0){
                                return settlementOrderResource.getUpdateCaluculateJob({id : ctrl.selectedCast.id, messageId: messageId});
                            }else{
                                return settlementOrderResource.getUpdateCaluculateOffer({id : ctrl.selectedCast.id, messageId: messageId});
                            }
                        })
                    }
                });
            }

             //【UIリニューアル】応募者一括判定モーダル遷移
            ctrl.openMultipleJudgementModal = function(){
                ctrl.targetSubscribers = [];
                //未検討と検討中キャストを選択
                for (var i = 0; i < ctrl.subscribers.length; i++) {
                    if (ctrl.subscribers[i].subscriberStatus == 0 || ctrl.subscribers[i].subscriberStatus == 3) {
                        ctrl.targetSubscribers.push(ctrl.subscribers[i]);
                    }
                }
                $modal.open({
                    templateUrl: 'modal_job_multiple_judgement',
                    controller: 'JobMultipleJudgementController as ctrl',
                    size: 'max600',
                    resolve: {
                        job : function () {
                            return angular.copy(ctrl.job);
                        },
                        subscribers : function () {
                            return angular.copy(ctrl.targetSubscribers);
                        }
                    }
                });
            }

            //【UIリニューアル】メッセージ一括送信モーダル遷移
            ctrl.openSendMessageModal = function(){
                ctrl.targetSubscribers = [];
                //検討中と合格キャストを選択
                for (var i = 0; i < ctrl.subscribers.length; i++) {
                    if (ctrl.job.jobType == 0) {
                        if (ctrl.subscribers[i].subscriberStatus == 2 || ctrl.subscribers[i].subscriberStatus == 3) {
                            ctrl.targetSubscribers.push(ctrl.subscribers[i]);
                        }
                    } else {
                        if (ctrl.subscribers[i].subscriberStatus == 6 || ctrl.subscribers[i].subscriberStatus == 7 || ctrl.subscribers[i].subscriberStatus == 8 || ctrl.subscribers[i].subscriberStatus == 9 || ctrl.subscribers[i].subscriberStatus == 10) {
                            ctrl.targetSubscribers.push(ctrl.subscribers[i]);
                        }
                    }
                }
                $modal.open({
                    templateUrl: 'modal_job_multiple_message_list',
                    controller: 'JobMultipleMessageListController as ctrl',
                    size: 'max600',
                    resolve: {
                        job : function () {
                            return angular.copy(ctrl.job);
                        },
                        subscribers : function () {
                            return angular.copy(ctrl.targetSubscribers);
                        }
                    }
                });
            }

            //【UIリニューアル】応募者リストモーダル遷移
            ctrl.openSubscriberModal = function(){
                $modal.open({
                    templateUrl: 'modal_job_subscriber_list',
                    controller: 'JobSubscriberListController as ctrl',
                    size: 'max600',
                    resolve: {
                        job : function () {
                            return angular.copy(ctrl.job);
                        }
                    }
                });
            }

         // 選考結果発表日の延長
            ctrl.openExtensionModal = function() {
                $modal.open({
                    templateUrl: 'modal_job_extension',
                    controller: 'JobExtensionController as ctrl',
                    size: 'max600',
                    backdrop: 'static',
                    resolve: {
                    	job : function () {
                            return {
                                job : angular.copy(ctrl.job),
                            }
                        }
                    }
                });
            };

            //【UIリニューアル】完了報告画面遷移
            ctrl.openJobReportPage = function(jobToken) {
                $timeout(function(){
                    $window.location.pathname = 'client/job/report/' + jobToken;
                },500)
            }

            // キャンセル
            ctrl.dismiss = function () {
                $modalInstance.dismiss();
            }
            
            /**
			 * offerTypeのラベル出力
			 */
			ctrl.getOfferTypeLabel = function(type) {
				return offerType[type];
			}

            ctrl.scroll = function() {
            	$('#messageArea').animate({scrollTop: $('.offer-cast__message--box__inner').innerHeight()}, 'fast');
            }

            //判定を促すメッセージ
            ctrl.openAlertMessage = function() {
            	bootstrapModal.alert('キャストへの判定を行ってください。<br />検討中、または合格にすることでメッセージを送信いただけます。').result.then(function () {});
            }

          //helpモーダルを生成
            ctrl.openHelpModal = function(){
                bootstrapModal.help('<img src="/images/model/client-icon.png" style="width:100%" alt=""/>',null,"アイコンの説明",0,0).result.then(function () {
                });
            }
            //ブラックリストに関する説明モーダル
            ctrl.openBlacklistModal = function(){
                $modal.open({
                    templateUrl: 'modal_blacklist',
                    controller: 'BlacklistController as ctrl'
                });
            }

            /**
            * 送信側かチェック
            * @param message
            * @returns {boolean}
             */
            ctrl.isSender = function (messageList) {
                if (messageList.senderId == ctrl.client.id && messageList.senderType == 1) {
                    return true;
                } else {
                    return false;
                }
            }

            // jobの再取得用
            ctrl.getJob = function () {

                jobDetailResource.getPage({ jobToken: ctrl.job.jobToken }, function (data) {

                    ctrl.init(data.hasTaxCode,data.job, data.counts, data.offerItem, data.castList, data.client, data.typeId, data.tagList);

                }, function (err) {
                    errorHandler.handle(err);
                    console.log(err);
                });
            }

            // hblab add 22/4/2021
            ctrl.hasNegativeTag = function(cast) {
                for (var i = 0; i < cast.genretags.length; i++) {
                    if (cast.genretags[i].negativeFlag == 1) {
                        return true;
                    }
                }

                return false;
            }

            // 戻る
            ctrl.dismiss = function () {
                //Close modal and back to list offer screen
                $modalInstance.dismiss();
            }

            // 初期処理呼び出し
            ctrl.init(jobDetailMap.hasTaxCode, jobDetailMap.job, jobDetailMap.counts, jobDetailMap.offerItem, jobDetailMap.castList, jobDetailMap.client, jobDetailMap.typeId, jobDetailMap.tagList);

            ctrl.browserDevice = function () {
                var userAgent = navigator.userAgent || navigator.vendor || window.opera;

                // Windows Phone must come first because its UA also contains "Android"
                if (/windows phone/i.test(userAgent)) {
                    return 0;
                }

                if (/Android/i.test(userAgent)) {
                    return 1;
                }

                // iOS detection from: http://stackoverflow.com/a/9039885/177710
                if (/iPad|iPhone|iPod/.test(userAgent) && !window.MSStream) {
                    return 2;
                }

                return -1;
            }

            ctrl.dowloadFile = function (message) {
                window.location.href = window.location.origin + "/download/file/" +  message.id;
            }
            ctrl.changeUrlImageToIcon = function (url) {
                return urlSmallService.changeUrlImageToIcon(url);
            }

            ctrl.replaceText = function (message) {
                const regex = /(\[link(?:\s+title\s*=\s*'([^']+)')?(?:\s+color\s*=\s*'([^']+)')?(?:\s+bold\s*=\s*'([^']+)')?\s*\])(((?!\[\/link\])(?:(\/cast\/post\/|\/client\/job\/))(.*))*)(\[\/link\])/g;
                if (regex.test(message)) {
                    message = message.replace(regex, function (match, p1, p2, p3, p4, p5) {
                        let fontWeight = p4 ? 'bold' : 'normal';
                        if (p5 && p5.includes('tabReport=true')) {
                            return '<a class="' + (p5 ? 'linkId' : '') + '" href="javascript:void(0);" onclick="redirect(true)" style="' + (p3 ? 'color:' + '#1faede' : '') + '; font-weight:' + fontWeight + '; text-decoration: underline">' + (p2 ? p2 : p5) + '<\/a>';
                        }
                        return '<a class="' + (p5 ? 'linkId' : '') + '" href="javascript:void(0);" onclick="redirect(false)" style="' + (p3 ? 'color:' + '#1faede' : '') + '; font-weight:' + fontWeight + '; text-decoration: underline">' + (p2 ? p2 : p5) + '<\/a>';
                    });
                }

                const regex2 = /(\[link\])(((?!\[\/link\]).)*)(\[\/link\])/g;
                if (regex2.test(message)) {
                    message = message.replace(regex2, function (match, p1, p2, p3, p4, p5) {
                        return p2;
                    });

                    return '<a href="' + message + '">' + message + '</a>';
                }

                return message.replace(/</g, '&lt;').replace(/>/g, '&gt;');
            }

            ctrl.calcFee = function(fee, tax) {
                return Math.floor(fee * (1 + (tax / 100)));
            }

            // Get cancel type when cast is cancel
            ctrl.getCancelType = function(type) {
                if (type) {
                    return ctrl.cancelType[type];
                }
            }

            ctrl.redirect = function (videoUrl) {
                $window.open(videoUrl, '_blank');
            };

            ctrl.checkStatus = function (subscriberStatus, settlementStatus, status) {
                console.log(settlementStatus);
                if (ctrl.job.jobType === 1 && status === "2") {
                    return subscriberStatus === "2" || subscriberStatus === "4";
                } else if (ctrl.job.jobType === 0 && status === "1") {
                    return subscriberStatus === "2" && settlementStatus === "0";
                } else if (ctrl.job.jobType === 0 && status === "2") {
                    return subscriberStatus === "2" && (settlementStatus === "1" || settlementStatus === "2");
                } else {
                    return subscriberStatus === status;
                }
            };
        }
    ]);
})();
