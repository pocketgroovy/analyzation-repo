(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('JobDetailController',
        ['$localStorage','$scope','$window', '$modal', '$sce', 'prefectureValue', 'genderValue', 'castGenreValue', '$timeout', 'jobResource', 'bootstrapModal', 'jobStatusDisplayValue', 'jobStatusGuideTextValue', 'subscriberStatusForClient', 'offerStatusForClient', 'jobSubscriberResource', 'errorHandler', 'modelLikeResource', 'messageResource', 'offerMessageResource', 'fileChecker', 'messageReplaceValue', 'subscriberResource', 'modalResolver', 'settlementOrderResource', 'offerRejectResource', 'editClientMessageTemplateService', 'clientOfferTypeValueResource', 'breakpointValue', 'stringUtil', 'castRecommendDetailResource', 'urlSmallService', "messageUrlService", 'countryValue', '$http', 'cancelType',
        function($localStorage,$scope,$window, $modal, $sce, prefectureValue, genderValue, castGenreValue, $timeout, jobResource, bootstrapModal, jobStatusDisplayValue, jobStatusGuideTextValue, subscriberStatusForClient, offerStatusForClient, jobSubscriberResource, errorHandler, modelLikeResource, messageResource, offerMessageResource, fileChecker, messageReplaceValue, subscriberResource, modalResolver, settlementOrderResource, offerRejectResource, editClientMessageTemplateService, clientOfferTypeValueResource, breakpointValue, stringUtil, castRecommendDetailResource , urlSmallService, messageUrlService, countryValue, $http, cancelType) {
            var ctrl = this;
            var now = new Date();
            //HBLAB 20210326 Default data
            ctrl.selectedRecommendedCastId = null;
            ctrl.showingRecommendedcast = null;
            ctrl.allRecommendCast = [];
            ctrl.castDetail = null;
            ctrl.clientDetail = null;
            ctrl.recommendDetail = null;
            ctrl.jobDetail = null;
            ctrl.logoDetail = null;
            ctrl.refineCastRecommendName = "";
            ctrl.countryValue = countryValue;

            // デバイス判断
            $(window).on('ready load resize', function() {
                var windowWidth = window.innerWidth;
                if (windowWidth > breakpointValue.pc) {
                    // PCの処理
                    ctrl.device = 'pc';
                } else {
                    // SPの処理
                    ctrl.device = 'sp';
                }

            });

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

            ctrl.job;
            ctrl.counts;

            //【UIリニューアル】タブの切り替え用
            ctrl.displayDetailMode = 0;
            ctrl.displayCastDetailMode = 0;

            $scope.$storage = $localStorage.$default({
                displayDetailMode: 0,
                selectedCastId: null
            });
            ctrl.displayDetailMode = $scope.$storage.displayDetailMode;
            ctrl.selectedCastId = $scope.$storage.selectedCastId;

            ctrl.subscribers;
            ctrl.refinedSubscribers;
            ctrl.selectedCast;

            ctrl.movieRecommend = null;
            ctrl.disableSendMessage = false;

            ctrl.cancelType = cancelType;

            var castNameFilter = null;
            var statusFilter = null;
            var statusFlgFilter = null;

            ctrl.changeURLFile = function (urlFile) {
                if (urlFile) {
                    var fileSplitArr = urlFile.split('/');
                    return fileSplitArr[0] + '/' + ctrl.jobDetail.obfuscatedJobId + '/' + fileSplitArr[2] + '/' + fileSplitArr[3];
                }
                return null;
            }

            //【UIリニューアル】初期処理
            ctrl.init = function(job, counts, offerItem, castList, castRecommendList) {
                ctrl.job = job;
                if (castRecommendList != null && castRecommendList.length > 0) {
                    var castId = castRecommendList[0].userId;
                    ctrl.castRecommendList = castRecommendList;
                    castRecommendDetailResource.get({modelId: castId, jobId: job.id}, function (castData) {
                        ctrl.castDetail = castData.cast;
                        ctrl.jobDetail = castData.job;
                        ctrl.clientDetail = castData.client;
                        ctrl.recommendDetail = castData.recommend;
                        ctrl.logoDetail = castData.logo;
                        var movieRecommend = "/uploaded/" + ctrl.changeURLFile(ctrl.recommendDetail.video);
                        ctrl.movieRecommend = $sce.trustAsResourceUrl(movieRecommend);
                        ctrl.image1Recommend = "/uploaded/" + ctrl.changeURLFile(ctrl.recommendDetail.image1);
                        ctrl.image2Recommend = "/uploaded/" + ctrl.changeURLFile(ctrl.recommendDetail.image2);
                    });
                    ctrl.recommendedCasts = castRecommendList; //HBLAB 20210326 Showing recommend casts
                    if (ctrl.recommendedCasts) {
                        for (var i = 0; i < ctrl.recommendedCasts.length; i++) {
                            ctrl.recommendedCasts[i].bmsImageHash1 = ctrl.setUrlIconListCast(ctrl.recommendedCasts[i].bmsImageHash1);
                        }
                    }
                    ctrl.allRecommendCast = castRecommendList; //HBLAB 20210326 All recommend casts
                    ctrl.selectedRecommendedCastId = castRecommendList[0].userId;
                }
                ctrl.counts = counts;
                ctrl.subscribers = castList;
                ctrl.refinedSubscribers = castList;
                if (ctrl.refinedSubscribers) {
                    for (var i = 0; i < ctrl.refinedSubscribers.length; i++) {
                        ctrl.refinedSubscribers[i].imagePath = ctrl.setUrlIconListCast(ctrl.refinedSubscribers[i].imagePath);
                    }
                }
                ctrl.notificationCastExtraction(castList);
                ctrl.offerRejectNotification(ctrl.offerRejectList);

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
                ctrl.setHeightScopeInformation();
                $scope.$watch('ctrl.displayCastDetailMode', function(data) {
                    if(data == 2){
                        ctrl.checkSettlement(ctrl.job.jobType, ctrl.selectedCastStatus, ctrl.selectedCastId);
                    }
                });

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

                ctrl.checkStartCCInvoice();
            }

            ctrl.checkStartCCInvoice = function () {
                $http.get('/enterprise/api/get-start-cc-invoice-time').then(function (response){
                    ctrl.startCCInvoiceTime = response.data;
                    if (new Date(ctrl.job.workStartDatetime) < new Date(ctrl.startCCInvoiceTime)) {
                        ctrl.isStartCCInvoice = false;
                    }else{
                        ctrl.isStartCCInvoice = true;
                    }
                });
            };

            ctrl.checkCancelJob = function (jobId, modelId) {
                $http.get('/client/api/job/cancel/check?jobId='+ jobId + '&modelId=' + modelId).then(function (response){
                    if(response.data?.jobCancel) {
                        ctrl.disableSendMessage = true;
                    } else {
                        ctrl.disableSendMessage = false;
                    }
                }).catch(() =>{
                    ctrl.disableSendMessage = false;
                });
            };
            // 決済催促モーダル表示 (モーダル表示条件：指名案件＆キャスト承認済み＆メッセージが5件以上の場合)
            ctrl.checkSettlement = function(jobType, subscriberStatus, subscriberId){
                if(jobType == 1 && subscriberStatus == 8){
                    offerMessageResource.query({id: subscriberId}, function(data){
                        if(data.length >= 5)
                        {
                            $modal.open({
                                templateUrl: 'job_prompt_payment_modal',
                                controller: 'JobPromptPaymentController as ctrl',
                                size: 'lg',
                            });
                        }
                    }, function(err){
                        errorHandler.handle(err);
                    });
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
                        templateUrl: 'reject_detail_modal',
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

            // 不成立詳細モーダル表示
            ctrl.openRejectDetailModal = function (cast) {
                $modal.open({
                    templateUrl: 'reject_detail_modal',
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

            ctrl.messageList;
            ctrl.isOpen;
            //【UIリニューアル】メッセージ詳細取得
            ctrl.getMessageList = function(subscriberId) {
                // 詳細を取得
                if(ctrl.job.jobType == 0 && subscriberId != null) {
                    messageResource.query({id: subscriberId}, function(data){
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
                    offerMessageResource.query({id: subscriberId}, function(data){
                        ctrl.messageList = data;
                        for (var i = 0; i < ctrl.messageList.length; i++) {
                            ctrl.messageList[i].hasPdf = fileChecker.isPdf(ctrl.messageList[i].img);
                            ctrl.messageList[i].hasPicture = fileChecker.isPicture(ctrl.messageList[i].img);
                        }
                    }, function(err){
                    errorHandler.handle(err);
                    });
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
            ctrl.selectCast = function (cast) {
                if (cast) {
                    ctrl.selectedCast = cast;
                    ctrl.selectedCastStatus = cast.subscriberStatus;
                    ctrl.selectedCastId = cast.id;
                    ctrl.setExperienceList(cast.experience);
                    ctrl.getIsOpenFlag(cast.id);
                    ctrl.checkCancelJob(ctrl.job.id, cast.userId);

                    ctrl.displayCastDetailMode = 0;

                    var genretagImgArray = [];  //タグ画像
                    var negativeImgArray = [];  //悪印象タグ
                    var genretagArray = [];     //タグのみ
                    ctrl.blacklistFlag = false;
                    // 動画ファイルパス設定（ホワイトリストの設定）
                    var moviePass = "/uploaded/subscriber/" + cast.id + "/" + cast.movie;
                    ctrl.moviePass = $sce.trustAsResourceUrl(moviePass);
                    // 動画ファイルが存在しない場合の判定に利用
                    ctrl.isNotShowMovie = typeof ctrl.selectedCast.movie === "undefined" || ctrl.selectedCast.movie == null;

                    ctrl.selectedCast.genretags.sort(function (a, b) {
                        if (a.upddate >= b.upddate) return -1;
                        if (a.upddate <= b.upddate) return 1;
                        return 0;
                    });

                    for (var i = 0; i < ctrl.selectedCast.genretags.length; i++) {
                        //ネガティブタグの処理
                        if (ctrl.selectedCast.genretags[i].displayAreaCastManagement != 0) {
                            if (ctrl.selectedCast.genretags[i].negativeFlag == 1) {
                                negativeImgArray.push(ctrl.selectedCast.genretags[i]);
                                ctrl.blacklistFlag = true;
                            } else {
                                if (ctrl.selectedCast.genretags[i].mainImg != null) {
                                    if (genretagImgArray.length < 3) {
                                        genretagImgArray.push(ctrl.selectedCast.genretags[i]);
                                    } else {
                                        genretagArray.push(ctrl.selectedCast.genretags[i]);
                                    }
                                } else {
                                    genretagArray.push(ctrl.selectedCast.genretags[i]);
                                }
                            }
                        }
                    }
                    ctrl.displayTagImage = genretagImgArray;
                    ctrl.displayTag = genretagArray;
                    ctrl.negativeTagImg = negativeImgArray;
                }
            }

            //【UIリニューアル】オファー詳細 ⇔ キャスト管理
            ctrl.changeDisplayMode = function(mode) {
                ctrl.displayDetailMode = mode;
                $scope.$storage.displayDetailMode = mode;
                ctrl.displayCastDetailMode = 0;
                ctrl.selectCast(ctrl.selectedCast);
            }

            //【UIリニューアル】プロフィール ⇔ エントリー詳細 ⇔ メッセージ
            ctrl.changeDisplayCastConfigMode = function(mode) {
                if (mode == 2) {
                    ctrl.getMessageList(ctrl.selectedCast.id);

                    $timeout(function(){
                    	ctrl.scroll();
                    },500)
                }
                ctrl.displayCastDetailMode = mode;
                $scope.$storage.displayCastDetailMode = mode;
            }

            // キャストジャンル表示
	        ctrl.displayCastGenre = function(cast) {
	        	var castGenreText = "";
                if(cast && cast.castGenreIdList){
                    for (var i = 0; i < cast.castGenreIdList.length; i++) {
                        if (i == cast.castGenreIdList.length - 1) {
                            castGenreText += ctrl.castGenreValue[cast.castGenreIdList[i]];
                        } else {
                            castGenreText += ctrl.castGenreValue[cast.castGenreIdList[i]] + " / ";
                        }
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
                    if(model.productionName == null || model.productionName == ''){
                        return '---';
                    }else{
                        return model.productionName;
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
            ctrl.getRefinedSubscribers = function(castName, status, statusFlg) {
                var subscribers = ctrl.subscribers;
                var tempSubscribers = [];
                var refinedSubscribers = [];
                var statusFlgSubscribers = [];
                castNameFilter = castName;
                statusFilter = status;
                statusFlgFilter = statusFlg;
                if (castName) {
                    for (var i = 0; i < subscribers.length; i++) {
                        if (subscribers[i].nickname.match(castName)) {
                            tempSubscribers.push(subscribers[i]);
                        }
                    }
                } else {
                    tempSubscribers = subscribers;
                }

                if (statusFlg) {
                    if(statusFlg == 1){
                        for (var i = 0; i < tempSubscribers.length; i++) {
                            if (tempSubscribers[i].candidateFlag == 1) {
                                statusFlgSubscribers.push(tempSubscribers[i]);
                            }
                        }
                    }

                    if(statusFlg == 2){
                        for (var i = 0; i < tempSubscribers.length; i++) {
                            if (tempSubscribers[i].externalCheckFlg == 1) {
                                statusFlgSubscribers.push(tempSubscribers[i]);
                            }
                        }
                    }

                } else {
                    statusFlgSubscribers = tempSubscribers;
                }

                if (status) {
                    for (var i = 0; i < statusFlgSubscribers.length; i++) {
                        if (statusFlgSubscribers[i].subscriberStatus == status) {
                            refinedSubscribers.push(statusFlgSubscribers[i]);
                        }
                    }
                } else {
                    refinedSubscribers = statusFlgSubscribers;
                }

                ctrl.refinedSubscribers = refinedSubscribers;

                if(ctrl.refinedSubscribers){
                    for(var i = 0; i < ctrl.refinedSubscribers.length  ; i++){
                        ctrl.refinedSubscribers[i].imagePath = ctrl.setUrlIconListCast(ctrl.refinedSubscribers[i].imagePath);
                    }
                }
                if (ctrl.refinedSubscribers.length > 0) {
                    ctrl.selectCast(ctrl.refinedSubscribers[0]);
                }
            }

            //【UIリニューアル】キャスト名（部分一致）入力したとき
            ctrl.getRefinedSubscribersByCastName = function(keyCode, castName, status, statusFlg) {
                if (keyCode == 13) {
                    ctrl.getRefinedSubscribers(castName, status, statusFlg);
                }
            }

            // 送信
            ctrl.send = function() {
                // replace url with link tag
                ctrl.message = messageUrlService.replaceURLs(ctrl.message);
                //HBLAB 210210525 Validate file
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
                    if (ctrl.img && (fileChecker.isPdf(ctrl.img))) {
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
                        senderType : 1,
                        jobId: ctrl.job.id,
                        modelId: ctrl.selectedCast.userId,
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
                    templateUrl: 'add_fee_modal',
                    controller: 'AddFeeController as ctrl',
                    size: 'lg',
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
            ctrl.edit = function(job, flag) {

                if (job.jobType == 0) {
                    if (flag) {
                        $timeout(function(){
                            $window.location.href = '/client/recruitment/' + job.jobToken + '?mode=copy';
                        }, 100)
                    } else {
                        $timeout(function(){
                            $window.location.href = '/client/recruitment/' + job.jobToken + '?mode=edit';
                        }, 100)
                    }
                } else {
                    //HBLAB 20210405 Change link depend on steps
                    $timeout(function(){
                        $window.location.href = '/client/cast-offer/1/' + job.jobToken;
                    }, 100) 
                }
            };

            //【UIリニューアル】お気に入り更新
            ctrl.addModelLike = function (modelIds,statusValue) {
                modelLikeResource.update({
                    modelIds: modelIds,
                    status: statusValue
                }, function (data) {
                    bootstrapModal.alert('お気に入りリストに登録しました').result.then(function () {});
                }, function (err) {
                    errorHandler.handle(err);
                });
            }

            //【UIリニューアル】お気に入り追加ボタンクリック時
            ctrl.modelLikeClick = function (modelId) {
                var modelIds = [];
                modelIds.push(modelId);
 
                ctrl.addModelLike(modelIds,1);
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
                    $modal.open({
                        templateUrl: 'job_status_update_modal',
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
                            },
                            jobType : function () {
                                return angular.copy(ctrl.job.jobType);
                            }
                        }
                    });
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

            //【UIリニューアル】決済詳細画面遷移
            ctrl.openJobSettlementDetailModal = function () {
                $modal.open({
                    templateUrl: 'settlement_detail_modal',
                    controller: 'JobSettlementDetailsController as ctrl',
                    size: 'lg',
                    resolve: {
                        job : function () {
                            return angular.copy(ctrl.job);
                        },
                        settlement : modalResolver.resolve(function(){
                            if(ctrl.job.jobType == 0){
                                return settlementOrderResource.getCaluculateJob({id : ctrl.job.id});
                            }else{
                                return settlementOrderResource.getCaluculateOffer({id : ctrl.job.id});
                            }
                        })
                    }
                });
            }

            //【UIリニューアル】決済後の増額決済詳細画面遷移（カード）
            ctrl.openJobAddSettlementDetailModal = function (messageId) {
                ctrl.selectedCast.messageId = messageId;
                $modal.open({
                    templateUrl: 'add_settlement_detail_modal',
                    controller: 'JobAddSettlementDetailsController as ctrl',
                    size: 'lg',
                    resolve: {
                        subscriber : function () {
                            return angular.copy(ctrl.selectedCast);
                        },
                        job : function () {
                            return angular.copy(ctrl.job);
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

            //【UIリニューアル】決済後の増額決済詳細画面遷移（カード以外）
            ctrl.openJobAddInvoiceDetailModal = function (messageId) {
                ctrl.selectedCast.messageId = messageId;
                $modal.open({
                    templateUrl: 'add_invoice_detail_modal',
                    controller: 'JobAddInvoiceDetailsController as ctrl',
                    size: 'lg',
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
                    templateUrl: 'job_multiple_judgement_modal',
                    controller: 'JobMultipleJudgementController as ctrl',
                    size: 'lg',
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
                        if (ctrl.subscribers[i].subscriberStatus == 7 || ctrl.subscribers[i].subscriberStatus == 8 || ctrl.subscribers[i].subscriberStatus == 9 || ctrl.subscribers[i].subscriberStatus == 10) {
                            ctrl.targetSubscribers.push(ctrl.subscribers[i]);
                        }
                    }
                }
                $modal.open({
                    templateUrl: 'job_multiple_message_list_modal',
                    controller: 'JobMultipleMessageListController as ctrl',
                    size: 'lg',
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
                    templateUrl: 'job_subscriber_list_modal',
                    controller: 'JobSubscriberListController as ctrl',
                    size: 'lg',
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
                    templateUrl: 'job_extension_modal',
                    controller: 'JobExtensionController as ctrl',
                    size: 'lg',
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

            // hblab add 05/04/2021
            var offerType = {};
            clientOfferTypeValueResource.query({}, function (response) {
                for(var i = 0 ; i < response.length ; i++){
                    offerType[response[i].value] = response[i].tagName;
                }
            });
            // end hblab add 05/04/2021
            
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
                    templateUrl: 'blacklist',
                    controller: 'BlacklistController as ctrl'
                });
            }
            
            // 動画表示判定
            ctrl.isShowMovie = function(movie, selectCastId, castId) { 
            	return movie!==null && selectCastId===castId ; 
            }

            //ネガティブタグが設定されているか
            ctrl.hasNegativeTag = function(cast) {
                for (var i = 0; i < cast.genretags.length; i++) {
                    if (cast.genretags[i].negativeFlag == 1) {
                        return true;
                    }
                }

                return false;
            }

            //キャスト名の文字数調整
            ctrl.adjustCastName = function (text) {
                if (text != null) {
                    if (text.length > 6) {
                        return text.substr(0, 6) + "...";
                    } else {
                        return text;
                    }
                } else {
                    return "";
                }
            }

            //HBLAB 20210405 Add function to get step to show
            function getJobStep(job) {
                var step = 1;

                //Step 1 required fields
                if (job.jobName && job.main && job.offerType) {
                    step = 2;
                }

                //Step 2 required fields
                if (job.workStartDatetime
                    && job.workEndDatetime
                    && job.workMeetingDatetime
                    && job.weatherCondition
                    && job.workPrefectureId
                    && job.workPlace
                    && job.castPreparation !== null
                    && job.clientPreparation !== null
                    && job.copyrightedMatterialLimit !== null
                    && job.appearanceFee !== null
                    && job.recruitmentStartDatetime
                    && job.recruitmentEndDatetime) {
                    //Nominate offer or normal offer
                    if(job.castIds) {
                        step = 3;
                    } else if (job.applicantCount !== null
                    && job.selectionMethod
                    && job.selectionAnnouncement) {
                        step = 3;
                    }
                }

                return step;
            }
            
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

            //HBLAB 20210405 Add function to get step to show
            function getJobStep(job) {
                var step = 1;

                //Step 1 required fields
                if (job.jobName && job.main && job.offerType) {
                    step = 2;
                }

                //Step 2 required fields
                if (job.workStartDatetime
                    && job.workEndDatetime
                    && job.workMeetingDatetime
                    && job.weatherCondition
                    && job.workPrefectureId
                    && job.workPlace
                    && job.castPreparation !== null
                    && job.clientPreparation !== null
                    && job.copyrightedMatterialLimit !== null
                    && job.appearanceFee !== null
                    && job.recruitmentStartDatetime
                    && job.recruitmentEndDatetime) {
                    //Nominate offer or normal offer
                    if(job.castIds) {
                        step = 3;
                    } else if (job.applicantCount !== null
                    && job.selectionMethod
                    && job.selectionAnnouncement) {
                        step = 3;
                    }
                }

                return step;
            }

            //HBLAB 20210405 Change link depend on steps
            ctrl.editByStep = function(job, step) {
                var stepByData = getJobStep(job);
                stepByData < step ? ctrl.goToEditStep(job, stepByData) : ctrl.goToEditStep(job, step);
            };

            ctrl.goToEditStep = function (job, step) {
                if (job.jobType == 0) {
                    //HBLAB 20210405 Change link depend on steps
                    $timeout(function(){
                        $window.location.href = '/client/recruitment/'+ step + '/' + job.jobToken;
                    }, 100)
                } else {
                    //HBLAB 20210405 Change link depend on steps
                    $timeout(function(){
                        $window.location.href = '/client/cast-offer/' + step + '/' + job.jobToken;
                    }, 100)
                }
            }

            //HBLAB 20210326 Select cast recommend function
            ctrl.changeSelectedRecommend = function (castId) {
                ctrl.setSeenFlag(castId);
                castRecommendDetailResource.get({modelId: castId, jobId: ctrl.job.id}, function (castData) {
                    ctrl.selectedRecommendedCastId = castId;
                    ctrl.castDetail = castData.cast;
                    ctrl.clientDetail = castData.client;
                    ctrl.recommendDetail = castData.recommend;
                    ctrl.jobDetail = castData.job;
                    ctrl.logoDetail = castData.logo;
                    var movieRecommend = "/uploaded/" + ctrl.changeURLFile(ctrl.recommendDetail.video);
                    ctrl.movieRecommend = $sce.trustAsResourceUrl(movieRecommend);
                    ctrl.image1Recommend = "/uploaded/" + ctrl.changeURLFile(ctrl.recommendDetail.image1);
                    ctrl.image2Recommend = "/uploaded/" + ctrl.changeURLFile(ctrl.recommendDetail.image2);
                    var video = document.getElementsByTagName('video')[0];
                    if(video)
                        video.load();
                });
            };

            ctrl.createOfferForCastRecommend = function (jobId,modelId) {
                castRecommendDetailResource.validate({modelId: modelId, jobId: jobId}, function (data) {
                    if(data.jobToken != null){
                        $window.location.href = "/client/cast-offer/1/"+data.jobToken;
                    }
                });
            };

            ctrl.getRefinedCastRecommendByCastName = function (keyCode, castName, status) {
                if (keyCode == 13) { //Enter pressed
                    ctrl.getRecommendedSubscribersByName(castName, status);
                }
            };

            //HBLAB 20210326 Change status to show recommend cast
            ctrl.getRecommendedSubscribersByName = function (castName, statusNumber) {
                var filteredCasts = [];
                console.log("name: "+ castName + " , status: "+statusNumber);
                ctrl.allRecommendCast.forEach(function (cast) {
                    var isFilteredCasts = true;
                    if (castName!= "" && !cast.userName.includes(castName)) {
                        isFilteredCasts = false;
                    }

                    if (!cast.status == statusNumber && statusNumber!= "") {
                        isFilteredCasts = false;
                    }

                    if (isFilteredCasts) {
                        filteredCasts.push(cast);
                    }
                });

                ctrl.recommendedCasts = filteredCasts;

            }

            ctrl.profile = function (urlCode) {
                if (urlCode != null) {
                    $window.open("/castlist/" + urlCode, "_blank");
                }
            };

            ctrl.setSeenFlag = function(castId){
                if(castId){
                    var user =  ctrl.recommendedCasts.find(e => e.userId == castId);
                    user.seenFlag = 1;
                }
            }

            ctrl.dowloadFile = function (message) {
                window.location.href = window.location.origin + "/download/file/" +  message.id;
            }

            ctrl.setUrlIconListCast = function (url) {
                return urlSmallService.changeUrlImageToIcon(url);
            }

            ctrl.dowloadCSV = function (message) {
                window.location.href = window.location.origin + "/client/api/subscriberCsv/" + ctrl.job.id + "?domainName=" + ctrl.domainNameGet
            }

            ctrl.openMultiplListFeatureeModal = function(){
                jobResource.getListSubscriber({id:ctrl.job.id}, function (data) {
                    ctrl.subscribers = data;
                    ctrl.targetSubscribers = [];
                    if (ctrl.targetSubscribers){
                        for (var i = 0; i < ctrl.subscribers.length; i++) {
                            if (ctrl.subscribers[i].subscriberStatus != 4){
                                ctrl.subscribers[i].imagePath = ctrl.setUrlIconListCast(ctrl.subscribers[i].imagePath);
                                ctrl.targetSubscribers.push(ctrl.subscribers[i]);
                            }
                        }
                    }

                    let instance = $modal.open({
                        templateUrl: 'candidate_displayed_in_list_feature_modal',
                        controller: 'JobMultipleListFeatureController as ctrl',
                        size: 'lg',
                        resolve: {
                            job : function () {
                                return angular.copy(ctrl.job);
                            },
                            subscribers : function () {
                                return angular.copy(ctrl.targetSubscribers);
                            }
                        }
                    });
                    instance.result.then(function () {
                    }, function () {
                        ctrl.getCastList();
                    })
                }, function (err) {
                });
            }

            ctrl.getCastList = function () {
                jobResource.getListSubscriber({id:ctrl.job.id}, function (data) {
                    ctrl.subscribers = data;
                    ctrl.getRefinedSubscribers(castNameFilter,statusFilter,statusFlgFilter);
                    ctrl.setHeightScopeInformation();
                }, function (err) {
                });
            }

            ctrl.validateInformation = function (){
                if( ctrl.selectedCast && ctrl.selectedCast.subscriberMyAppeal ||
                    ctrl.job.freeQuestion1 ||
                    ctrl.job.freeQuestion2 ||
                    ctrl.job.freeQuestion3 ||
                    ctrl.job.freeQuestion4 ||
                    ctrl.job.freeQuestion5 ||
                    ctrl.job.picture1Caption ||
                    ctrl.job.picture2Caption ||
                    ctrl.job.movieCaption){
                    return false;
                }
                return true;

            }

            ctrl.setHeightScopeInformation = function (){
                var height = 119;
                height += ctrl.subscribers.length * 97;
                document.getElementsByClassName("offerCast-right__entryDetail--questionAnswer")[0].style.minHeight = height + "px";
            }

            // Get cancel type when cast is cancel
            ctrl.getCancelType = function(type) {
                if (type) {
                    return ctrl.cancelType[type];
                }
            }

        }
    ]);
})();
